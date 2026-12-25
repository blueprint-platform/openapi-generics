"""Check a consumer-selected generator against the installed Maven codegen parent."""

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
NS = {"m": "http://maven.apache.org/POM/4.0.0"}
MAVEN_VERSION_ELEMENT = "m:version"
OAG_GROUP = "org.openapitools"
GENERATOR = "openapi-generator"
PLUGIN = f"{GENERATOR}-maven-plugin"
CORE = f"{GENERATOR}-core"


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def pom_value(element, path):
    return element.findtext(path, namespaces=NS)


def verify_effective_pom(path, version):
    pom = ET.parse(path).getroot()
    managed = pom.findall("m:dependencyManagement/m:dependencies/m:dependency", NS)
    require(
        not any(pom_value(dep, "m:groupId") == OAG_GROUP for dep in managed),
        "Platform dependency management pins OpenAPI Generator in the consumer",
    )

    plugin = pom.find(f"./m:build/m:plugins/m:plugin[m:artifactId='{PLUGIN}']", NS)
    require(
        plugin is not None and pom_value(plugin, MAVEN_VERSION_ELEMENT) == version,
        "Wrong Maven plugin version",
    )
    dependencies = {
        pom_value(dep, "m:artifactId"): pom_value(dep, MAVEN_VERSION_ELEMENT)
        for dep in plugin.findall("m:dependencies/m:dependency", NS)
        if pom_value(dep, "m:groupId") == OAG_GROUP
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


def main():
    if len(sys.argv) != 3:
        raise SystemExit(f"Usage: {Path(__file__).name} MAVEN_LOCAL_REPOSITORY GENERATOR_VERSION")
    repository, version = Path(sys.argv[1]).resolve(), sys.argv[2]
    platform_pom = ET.parse(ROOT / "pom.xml").getroot()
    platform = pom_value(platform_pom, MAVEN_VERSION_ELEMENT)
    reference = pom_value(platform_pom, "m:properties/m:openapi-generator.version")
    require(version != reference, "The consumer fixture must select a version different from the platform reference")

    with TemporaryDirectory(prefix="openapi-generics-maven-consumer-") as temporary:
        fixture = Path(temporary)
        project = fixture / "maven"
        shutil.copytree(
            ROOT / "quickstart/maven",
            project,
            ignore=shutil.ignore_patterns("target", ".flattened-pom.xml"),
        )
        shutil.copyfile(ROOT / "quickstart/spec.yaml", fixture / "spec.yaml")

        pom_file = project / "pom.xml"
        pom = ET.parse(pom_file)
        parent = pom.find("m:parent", NS)
        parent.find(MAVEN_VERSION_ELEMENT, NS).text = platform
        properties = pom.find("m:properties", NS)
        properties.find("m:openapi-generator.version", NS).text = version
        # The alignment check runs in the JDK 21 core job.
        properties.find("m:java.version", NS).text = "21"
        ET.register_namespace("", NS["m"])
        pom.write(pom_file, encoding="utf-8", xml_declaration=True)

        maven = ["mvn", "-B", "-ntp", f"-Dmaven.repo.local={repository}"]
        effective = project / "effective.xml"
        subprocess.run(
            [*maven, "org.apache.maven.plugins:maven-help-plugin:3.6.0:effective-pom", f"-Doutput={effective}"],
            cwd=project, check=True,
        )
        verify_effective_pom(effective, version)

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
        require(
            not any(Path(entry).name.startswith(f"{GENERATOR}-") for entry in classpath),
            "Generator tooling leaked onto the consumer application classpath",
        )
        generated = project / "target/generated-sources/openapi/src/gen/java/example/generated/model"
        binding = (generated / "ServiceResponseGreeting.java").read_text()
        require(re.search(r"extends\s+ServiceResponse\s*<Greeting>", binding), "Missing shared generic binding")
        require(not (generated / "Meta.java").exists(), "Generated duplicate shared metadata")
        for name in (
            "example/UseClient",
            "example/generated/api/GreetingApi",
            "example/generated/model/ServiceResponseGreeting",
        ):
            require((project / f"target/classes/{name}.class").is_file(), f"Missing compiled class: {name}")
        require("{{>api_wrapper}}" in template.read_text(), "Generated client did not have the patched model template")
        print(f"PASS: consumer-selected OpenAPI Generator {version} aligned from extraction to compiled client")


if __name__ == "__main__":
    main()
