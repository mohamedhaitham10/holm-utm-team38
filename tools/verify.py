"""Check model names, signatures and navigable association roles against the completed Java source."""
from pathlib import Path
import json, re

model = json.loads(Path("model/HOLM_D5.mdj").read_text(encoding="utf8"))
root = next(x for x in model["ownedElements"] if x["name"] == "holm")
types = {}
def visit(pkg, path):
    for x in pkg.get("ownedElements", []):
        if x["_type"] == "UMLPackage":
            visit(x, path + "." + x["name"])
        elif x["_type"] in ("UMLClass","UMLEnumeration","UMLInterface"):
            types[x["_id"]] = (path, x)
visit(root, "holm")
def typename(t):
    return types[t["$ref"]][1]["name"] if isinstance(t, dict) else t
def require(text):
    if text not in source:
        raise AssertionError(f"{name} is missing {text}")
attributes = operations = roles = 0
for pkg, x in types.values():
    name = x["name"]
    file = Path("src/main/java", *pkg.split("."), name + ".java")
    source = re.sub(r"\s+", " ", file.read_text(encoding="utf8"))
    require(f"package {pkg};")
    kind = {"UMLEnumeration":"enum","UMLClass":"class","UMLInterface":"interface"}[x["_type"]]
    require(f"{x.get('visibility','public')} {kind} {name} ")
    if kind == "enum":
        require(", ".join(i["name"] for i in x["literals"]))
    for a in x.get("attributes",[]):
        require(f"{a['visibility']} {typename(a['type'])} {a['name']}")
        attributes += 1
    for op in x.get("operations",[]):
        params = op.get("parameters",[])
        args = ", ".join(typename(p["type"]) + " " + p["name"] for p in params if p["direction"] != "return")
        ret = next((typename(p["type"]) for p in params if p["direction"] == "return"),"void")
        prefix = "" if op["name"] == name else ret + " "
        require(f"{op['visibility']} {prefix}{op['name']}({args})")
        operations += 1
    for rel in x.get("ownedElements",[]):
        if rel["_type"] != "UMLAssociation": continue
        e = rel["end2"]
        if e["navigable"] != "navigable": continue
        t = typename(e["reference"])
        if "*" in e["multiplicity"]: t = "List<" + t + ">"
        if e["multiplicity"] == "2": t += "[]"
        require(f"{e['visibility']} {t} {e['name']}")
        roles += 1
    if pkg != "holm.dataaccess":
        assert "java.sql" not in source and "SELECT " not in source
    if pkg == "holm.view":
        assert "holm.dataaccess" not in source
print(f"PASS {len(types)} types, {attributes} attributes, {operations} operations, {roles} navigable roles")

