"""Check generator alignment and dependency ownership with the installed Maven codegen parent."""

import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
from tempfile import TemporaryDirectory
import xml.etree.ElementTree as ET
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
POM_FILENAME = "pom.xml"
POM_NAMESPACE = "http://maven.apache.org/POM/4.0.0"
NS = {"m": POM_NAMESPACE}
MAVEN_GROUP_ID_ELEMENT = "m:groupId"
MAVEN_VERSION_ELEMENT = "m:version"
OAG_GROUP = "org.openapitools"
GENERATOR = "openapi-generator"
PLUGIN = f"{GENERATOR}-maven-plugin"
CORE = f"{GENERATOR}-core"
PLATFORM_GROUP = "io.github.blueprint-platform"
CONTRACT = "openapi-generics-contract"
SPRINGDOC_GROUP = "org.springdoc"


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def pom_value(element, path):
    return element.findtext(path, namespaces=NS)


def add_dependency(dependencies, group, artifact, version):
    dependency = ET.SubElement(dependencies, f"{{{POM_NAMESPACE}}}dependency")
    for tag, value in (("groupId", group), ("artifactId", artifact), ("version", version)):
        ET.SubElement(dependency, f"{{{POM_NAMESPACE}}}{tag}").text = value


def verify_contract_dependency(pom, version):
    contract = f"m:dependency[{MAVEN_GROUP_ID_ELEMENT}='{PLATFORM_GROUP}'][m:artifactId='{CONTRACT}']"
    for section in ("m:dependencies", "m:dependencyManagement/m:dependencies"):
        dependency = pom.find(f"{section}/{contract}", NS)
        require(
            dependency is not None
            and pom_value(dependency, MAVEN_VERSION_ELEMENT) == version
            and pom_value(dependency, "m:scope") in (None, "compile"),
            f"Expected {CONTRACT}:{version} in compile scope under {section}",
        )


def verify_effective_pom(pom, version):
    managed = pom.findall("m:dependencyManagement/m:dependencies/m:dependency", NS)
    require(
        not any(pom_value(dep, MAVEN_GROUP_ID_ELEMENT) == OAG_GROUP for dep in managed),
        "Platform dependency management pins OpenAPI Generator in the consumer",
    )
    require(
        not any(pom_value(dep, MAVEN_GROUP_ID_ELEMENT) == SPRINGDOC_GROUP for dep in managed),
        "The codegen parent adds Springdoc dependency management to the consumer",
    )

    plugin = pom.find(f"./m:build/m:plugins/m:plugin[m:artifactId='{PLUGIN}']", NS)
    require(
        plugin is not None and pom_value(plugin, MAVEN_VERSION_ELEMENT) == version,
        "Wrong Maven plugin version",
    )
    dependencies = {
        pom_value(dep, "m:artifactId"): pom_value(dep, MAVEN_VERSION_ELEMENT)
        for dep in plugin.findall("m:dependencies/m:dependency", NS)
        if pom_value(dep, MAVEN_GROUP_ID_ELEMENT) == OAG_GROUP
    }
    require(
        dependencies == {CORE: version, GENERATOR: version},
        f"Wrong generator plugin dependencies: {dependencies}",
    )
    extraction = pom.find(
        "./m:build/m:plugins/m:plugin[m:artifactId='maven-dependency-plugin']"
        "/m:executions/m:execution[m:id='extract-openapi-model-template']"
        "/m:configuration/m:artifactItems/m:artifactItem",
        NS,
    )
    expected = {"groupId": OAG_GROUP, "artifactId": GENERATOR, "version": version}
    require(
        extraction is not None and all(pom_value(extraction, f"m:{key}") == value for key, value in expected.items()),
        "Template extraction does not select the consumer generator",
    )


def verify_platform_bom(pom, platform):
    managed = [
        (
            pom_value(dep, MAVEN_GROUP_ID_ELEMENT),
            pom_value(dep, "m:artifactId"),
            pom_value(dep, MAVEN_VERSION_ELEMENT),
        )
        for dep in pom.findall("m:dependencyManagement/m:dependencies/m:dependency", NS)
    ]
    expected = [(PLATFORM_GROUP, artifact, platform) for artifact in (CONTRACT, "openapi-generics-server-starter")]
    require(sorted(managed) == sorted(expected), f"Unexpected platform BOM dependency management: {managed}")
    require(not pom.findall("m:dependencies/m:dependency", NS), "Platform BOM adds project dependencies")


def verify_loaded_classes(log, version):
    for artifact, java_class in (
        (PLUGIN, "org.openapitools.codegen.plugin.CodeGenMojo"),
        (CORE, "org.openapitools.codegen.meta.GeneratorMetadata"),
        (GENERATOR, "org.openapitools.codegen.DefaultGenerator"),
    ):
        sources = re.findall(rf"\b{re.escape(java_class)} source: (.+)", log)
        require(
            sources and all(source.endswith(f"/{artifact}-{version}.jar") for source in sources),
            f"{java_class} loaded from unexpected sources: {sources}",
        )


def verify_generated_formatting(maven, project, pom, generated_models):
    pom.find("m:build/m:plugins", NS).append(ET.fromstring(f"""
        <plugin xmlns="{POM_NAMESPACE}">
          <groupId>com.diffplug.spotless</groupId>
          <artifactId>spotless-maven-plugin</artifactId>
          <configuration>
            <java>
              <includes><include>src/main/java/**/*.java</include></includes>
            </java>
          </configuration>
        </plugin>
    """))
    pom.write(project / POM_FILENAME, encoding="utf-8", xml_declaration=True)

    handwritten = project / "src/main/java/example/HandwrittenFormattingProbe.java"
    generated = generated_models / "GeneratedFormattingProbe.java"
    handwritten_source = "package example;\n\nfinal class HandwrittenFormattingProbe{ }\n"
    generated_source = (
        "package example.generated.model;\n\nimport java.util.List;\n\nfinal class GeneratedFormattingProbe{ }\n"
    )
    handwritten.write_text(handwritten_source, encoding="utf-8")
    generated.write_text(generated_source, encoding="utf-8")

    apply = "com.diffplug.spotless:spotless-maven-plugin:apply"
    generated_apply = f"{apply}@spotless-apply-generated"
    subprocess.run([*maven, "-Dopenapi.generics.skip=true", generated_apply], cwd=project, check=True)
    require(generated.read_text(encoding="utf-8") == generated_source, "Formatting ran when skipped")
    require(handwritten.read_text(encoding="utf-8") == handwritten_source, "Formatting ran when skipped")

    subprocess.run([*maven, generated_apply], cwd=project, check=True)
    require(
        handwritten.read_text(encoding="utf-8") == handwritten_source,
        "Generated formatter changed handwritten Java",
    )
    normalized = "package example.generated.model;\n\nfinal class GeneratedFormattingProbe {}\n"
    require(
        generated.read_text(encoding="utf-8") == normalized,
        "Generated formatter did not remove the unused import and format generated Java",
    )

    generated.write_text(generated_source, encoding="utf-8")
    subprocess.run([*maven, apply], cwd=project, check=True)
    require(
        handwritten.read_text(encoding="utf-8") != handwritten_source,
        "Consumer formatter did not format handwritten Java",
    )
    require(
        generated.read_text(encoding="utf-8") == generated_source,
        "Consumer formatter changed generated Java",
    )


def main():
    if len(sys.argv) not in (2, 3):
        raise SystemExit(f"Usage: {Path(__file__).name} MAVEN_LOCAL_REPOSITORY [GENERATOR_VERSION]")
    repository = Path(sys.argv[1]).resolve()
    platform_pom = ET.parse(ROOT / POM_FILENAME).getroot()
    platform = pom_value(platform_pom, MAVEN_VERSION_ELEMENT)
    producer_pom = ET.parse(ROOT / "samples/spring-boot-4/customer-service" / POM_FILENAME).getroot()
    springdoc = pom_value(producer_pom, "m:properties/m:springdoc-openapi-starter.version")
    reference = pom_value(platform_pom, "m:properties/m:openapi-generator.version")
    inherits_reference = len(sys.argv) == 2
    version = reference if inherits_reference else sys.argv[2]
    if not inherits_reference:
        require(version != reference, "The consumer override must differ from the platform reference")

    with TemporaryDirectory(prefix="openapi-generics-maven-consumer-") as temporary:
        fixture = Path(temporary)
        project = fixture / "maven"
        shutil.copytree(
            ROOT / "quickstart/maven",
            project,
            ignore=shutil.ignore_patterns("target", ".flattened-pom.xml"),
        )
        shutil.copyfile(ROOT / "quickstart/spec.yaml", fixture / "spec.yaml")

        pom_file = project / POM_FILENAME
        pom = ET.parse(pom_file)
        parent = pom.find("m:parent", NS)
        parent.find(MAVEN_VERSION_ELEMENT, NS).text = platform
        properties = pom.find("m:properties", NS)
        generator_version = properties.find("m:openapi-generator.version", NS)
        if inherits_reference:
            properties.remove(generator_version)
            # Check the reference's upstream record branch alongside the platform's wrapper branch.
            config_options = pom.find(
                f"m:build/m:plugins/m:plugin[m:artifactId='{PLUGIN}']"
                "/m:executions/m:execution[m:id='generate-client']/m:configuration/m:configOptions",
                NS,
            )
            ET.SubElement(config_options, f"{{{POM_NAMESPACE}}}useRecords").text = "true"
        else:
            generator_version.text = version
        # The alignment check runs in the JDK 21 core job.
        properties.find("m:java.version", NS).text = "21"
        # Select the Boot 4 producer's Springdoc version in the consumer fixture only.
        add_dependency(
            pom.find("m:dependencies", NS),
            SPRINGDOC_GROUP,
            "springdoc-openapi-starter-webmvc-ui",
            springdoc,
        )
        ET.register_namespace("", NS["m"])
        pom.write(pom_file, encoding="utf-8", xml_declaration=True)

        maven = ["mvn", "-B", "-ntp", f"-Dmaven.repo.local={repository}"]
        effective_pom_goal = [*maven, "org.apache.maven.plugins:maven-help-plugin:3.6.0:effective-pom"]
        bom_effective = project / "effective-platform-bom.xml"
        subprocess.run(
            [
                *effective_pom_goal,
                f"-Dartifact={PLATFORM_GROUP}:openapi-generics-platform-bom:{platform}",
                f"-Doutput={bom_effective}",
            ],
            cwd=project,
            check=True,
        )
        verify_platform_bom(ET.parse(bom_effective).getroot(), platform)

        effective = project / "effective.xml"
        subprocess.run([*effective_pom_goal, f"-Doutput={effective}"], cwd=project, check=True)
        consumer = ET.parse(effective).getroot()
        verify_effective_pom(consumer, version)
        verify_contract_dependency(consumer, platform)

        subprocess.run([*maven, "dependency:unpack@extract-openapi-model-template"], cwd=project, check=True)
        template = project / "target/effective-templates/Java/model.mustache"
        jar = repository / "org/openapitools" / GENERATOR / version / f"{GENERATOR}-{version}.jar"
        with ZipFile(jar) as generator:
            require(template.read_bytes() == generator.read("Java/model.mustache"), "Extracted template bytes differ")

        env = os.environ.copy()
        env["MAVEN_OPTS"] = f"{env.get('MAVEN_OPTS', '')} -Xlog:class+load=info:file=generator-classes.log"
        subprocess.run(
            [*maven, "verify", "dependency:build-classpath", "-Dmdep.outputFile=target/consumer-classpath.txt"],
            cwd=project, env=env, check=True,
        )
        verify_loaded_classes((project / "generator-classes.log").read_text(), version)

        classpath = (project / "target/consumer-classpath.txt").read_text().strip().split(os.pathsep)
        jars = [Path(entry).name for entry in classpath]
        require(
            not any(jar.startswith(f"{GENERATOR}-") for jar in jars),
            "Generator tooling leaked onto the consumer application classpath",
        )
        springdoc_common = [jar for jar in jars if jar.startswith("springdoc-openapi-starter-common-")]
        require(
            springdoc_common == [f"springdoc-openapi-starter-common-{springdoc}.jar"],
            f"Expected Springdoc common {springdoc} on the consumer classpath, found {springdoc_common}",
        )
        generated = project / "target/generated-sources/openapi/src/gen/java/example/generated/model"
        binding = (generated / "ServiceResponseGreeting.java").read_text()
        require(re.search(r"extends\s+ServiceResponse\s*<Greeting>", binding), "Missing shared generic binding")
        if inherits_reference:
            greeting = (generated / "Greeting.java").read_text()
            require(
                re.search(r"\brecord\s+Greeting\s*\(", greeting),
                "Ordinary Greeting model was not generated as a record",
            )
        require(not (generated / "Meta.java").exists(), "Generated duplicate shared metadata")
        for name in (
            "example/UseClient",
            "example/generated/api/GreetingApi",
            "example/generated/model/Greeting",
            "example/generated/model/ServiceResponseGreeting",
        ):
            require((project / f"target/classes/{name}.class").is_file(), f"Missing compiled class: {name}")
        require("{{>api_wrapper}}" in template.read_text(), "Generated client did not have the patched model template")

        verify_generated_formatting(maven, project, pom, generated)

        # Effective POM evaluation can verify a distinct consumer version without resolving it.
        override = "consumer-contract-override"
        add_dependency(pom.find("m:dependencyManagement/m:dependencies", NS), PLATFORM_GROUP, CONTRACT, override)
        pom.write(pom_file, encoding="utf-8", xml_declaration=True)
        overridden = project / "effective-contract-override.xml"
        subprocess.run([*effective_pom_goal, f"-Doutput={overridden}"], cwd=project, check=True)
        verify_contract_dependency(ET.parse(overridden).getroot(), override)

        if inherits_reference:
            print(f"PASS: inherited OpenAPI Generator {version} aligned and compiled a record payload and wrapper")
        else:
            print(f"PASS: consumer-selected OpenAPI Generator {version} aligned from extraction to compiled client")
        print(f"PASS: consumer-selected Springdoc common {springdoc} resolved and the compile contract remained overridable")
        print(f"PASS: installed platform BOM {platform} manages only the contract and server starter")
        print("PASS: generated and consumer Spotless formatting kept separate source scopes")


if __name__ == "__main__":
    main()
