"""Verify the license files in the platform's locally built JARs."""
import sys
from pathlib import Path
from xml.etree import ElementTree
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
MAVEN_NS = {"m": "http://maven.apache.org/POM/4.0.0"}
CODEGEN = "openapi-generics-java-codegen"
GRADLE_PLUGIN = "openapi-generics-gradle-plugin"
MODULES = {
    "maven": ["openapi-generics-contract", "openapi-generics-server-starter", CODEGEN],
    "gradle": [GRADLE_PLUGIN],
}


def verify_entry(archive, entry, source):
    expected = source.read_bytes()
    if not expected.strip() or archive.namelist().count(entry) != 1 or archive.read(entry) != expected:
        raise SystemExit(f"{archive.filename}: expected exactly one {entry} matching {source}")


if len(sys.argv) != 2 or sys.argv[1] not in MODULES:
    raise SystemExit(f"Usage: {Path(sys.argv[0]).name} maven|gradle")

version = ElementTree.parse(ROOT / "pom.xml").findtext("m:version", namespaces=MAVEN_NS)
for module in MODULES[sys.argv[1]]:
    output = ROOT / module / ("build/libs" if module == GRADLE_PLUGIN else "target")
    for suffix in ("", "-sources", "-javadoc"):
        jar = output / f"{module}-{version}{suffix}.jar"
        with ZipFile(jar) as archive:
            verify_entry(archive, "META-INF/LICENSE", ROOT / "LICENSE")
            if module == CODEGEN and suffix != "-javadoc":
                verify_entry(archive, "META-INF/Apache-2.0.txt", ROOT / "licenses/Apache-2.0.txt")
                verify_entry(archive, "META-INF/NOTICE", ROOT / CODEGEN / "src/main/resources/META-INF/NOTICE")
        print(f"PASS: {jar.name}")
