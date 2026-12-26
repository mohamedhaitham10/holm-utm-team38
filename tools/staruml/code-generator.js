const fs = require("fs");
const path = require("path");
const codegen = require("./codegen-utils");

function getElemPath(elem, imports, curPackage) {
   
  var owner = elem._parent;
  var _name = elem.name;
  while (owner instanceof type.UMLClass || owner instanceof type.UMLInterface) {
    if (owner.name.length > 0) {
      _name = owner.name + "." + _name;
    } else {
      _name = "." + _name;
    }
    elem = owner;
    owner = owner._parent;
  }

  var _fullImport = elem.name;
  var _import = "";
  if (owner !== null && owner !== curPackage) {
    while (owner instanceof type.UMLPackage) {
      _import = _fullImport;  
      _fullImport = owner.name + "." + _fullImport;
      owner = owner._parent;
    }
    imports.add(_import);
  }

  return _name;
}

class JavaCodeGenerator {

  constructor(baseModel, basePath) {
     
    this.baseModel = baseModel;

    this.basePath = basePath;
  }

  getIndentString(options) {
    if (options.useTab) {
      return "\t";
    } else {
      var i;
      var len;
      var indent = [];
      for (i = 0, len = options.indentSpaces; i < len; i++) {
        indent.push(" ");
      }
      return indent.join("");
    }
  }

  generate(elem, basePath, options, curPackage) {
    var fullPath;
    var codeWriter;
    var codeWriter2;

    var imports = new Set();

    if (elem instanceof type.UMLPackage) {
      fullPath = path.join(basePath, elem.name);
      fs.mkdirSync(fullPath);
      if (Array.isArray(elem.ownedElements)) {
        elem.ownedElements.forEach((child) => {
          return this.generate(child, fullPath, options, elem);
        });
      }
    } else if (elem instanceof type.UMLClass) {
       
      if (elem.stereotype === "annotationType") {
        fullPath = path.join(basePath, elem.name + ".java");
        codeWriter = new codegen.CodeWriter(this.getIndentString(options));
        this.writePackageDeclaration(
          codeWriter,
          elem,
          options,
          imports,
          curPackage,
        );

        codeWriter2 = new codegen.CodeWriter(this.getIndentString(options));
        this.writeAnnotationType(
          codeWriter2,
          elem,
          options,
          imports,
          curPackage,
        );

        if (imports.size > 0) {
          codeWriter.writeLine();
          imports.forEach(function (v, i, s) {
            codeWriter.writeLine("import " + v + ";");
          });
        }
        codeWriter.writeLine();
        codeWriter.writeLine("import java.io.*;");
        codeWriter.writeLine("import java.util.*;");
        codeWriter.writeLine("\n");

        fs.writeFileSync(
          fullPath,
          codeWriter.getData() + codeWriter2.getData(),
        );
         
      } else {
        fullPath = basePath + "/" + elem.name + ".java";
        codeWriter = new codegen.CodeWriter(this.getIndentString(options));
        this.writePackageDeclaration(
          codeWriter,
          elem,
          options,
          imports,
          curPackage,
        );

        codeWriter2 = new codegen.CodeWriter(this.getIndentString(options));
        this.writeClass(codeWriter2, elem, options, imports, curPackage);

        if (imports.size > 0) {
          codeWriter.writeLine();
          imports.forEach(function (v, i, s) {
            codeWriter.writeLine("import " + v + ";");
          });
        }
        codeWriter.writeLine();
        codeWriter.writeLine("import java.io.*;");
        codeWriter.writeLine("import java.util.*;");
        codeWriter.writeLine("\n");

        fs.writeFileSync(
          fullPath,
          codeWriter.getData() + codeWriter2.getData(),
        );
      }

    } else if (elem instanceof type.UMLInterface) {
      fullPath = basePath + "/" + elem.name + ".java";
      codeWriter = new codegen.CodeWriter(this.getIndentString(options));
      this.writePackageDeclaration(
        codeWriter,
        elem,
        options,
        imports,
        curPackage,
      );

      codeWriter2 = new codegen.CodeWriter(this.getIndentString(options));
      this.writeInterface(codeWriter2, elem, options, imports, curPackage);

      if (imports.size > 0) {
        codeWriter.writeLine();
        imports.forEach(function (v, i, s) {
          codeWriter.writeLine("import " + v + ";");
        });
      }
      codeWriter.writeLine();
      codeWriter.writeLine("import java.io.*;");
      codeWriter.writeLine("import java.util.*;");
      codeWriter.writeLine("\n");

      fs.writeFileSync(fullPath, codeWriter.getData() + codeWriter2.getData());

    } else if (elem instanceof type.UMLEnumeration) {
      fullPath = basePath + "/" + elem.name + ".java";
      codeWriter = new codegen.CodeWriter(this.getIndentString(options));
      this.writePackageDeclaration(
        codeWriter,
        elem,
        options,
        imports,
        curPackage,
      );

      codeWriter2 = new codegen.CodeWriter(this.getIndentString(options));
      this.writeEnum(codeWriter2, elem, options, imports, curPackage);

      if (imports.size > 0) {
        codeWriter.writeLine();
        imports.forEach(function (v, i, s) {
          codeWriter.writeLine("import " + v + ";");
        });
      }
      codeWriter.writeLine("\n");

      fs.writeFileSync(fullPath, codeWriter.getData() + codeWriter2.getData());
    }
  }

  getVisibility(elem) {
    switch (elem.visibility) {
      case type.UMLModelElement.VK_PUBLIC:
        return "public";
      case type.UMLModelElement.VK_PROTECTED:
        return "protected";
      case type.UMLModelElement.VK_PRIVATE:
        return "private";
    }
    return null;
  }

  getModifiers(elem) {
    var modifiers = [];
    var visibility = this.getVisibility(elem);
    if (visibility) {
      modifiers.push(visibility);
    }
    if (elem.isStatic === true) {
      modifiers.push("static");
    }
    if (elem.isAbstract === true) {
      modifiers.push("abstract");
    }
    if (elem.isFinalSpecialization === true || elem.isLeaf === true) {
      modifiers.push("final");
    }
    if (elem.concurrency === type.UMLBehavioralFeature.CCK_CONCURRENT) {
      modifiers.push("synchronized");
    }

    return modifiers;
  }

  getSuperClasses(elem) {
    var generalizations = app.repository.getRelationshipsOf(
      elem,
      function (rel) {
        return rel instanceof type.UMLGeneralization && rel.source === elem;
      },
    );
    return generalizations.map(function (gen) {
      return gen.target;
    });
  }

  getSuperInterfaces(elem) {
    if (elem instanceof type.UMLClass) {
      var realizations = app.repository.getRelationshipsOf(
        elem,
        function (rel) {
          return (
            rel instanceof type.UMLInterfaceRealization && rel.source === elem
          );
        },
      );
      return realizations.map(function (gen) {
        return gen.target;
      });
    } else {
      return this.getSuperClasses(elem);
    }
  }

  collectExtends(elem, allExtendsSet, allExtends) {
    var _exts = this.getSuperClasses(elem);
    for (var i = 0; i < _exts.length; i++) {
      var _ext = _exts[i];
      this.collectExtends(_ext, allExtendsSet, allExtends);
      if (!allExtendsSet.has(_ext)) {
        allExtendsSet.add(_ext);
        allExtends.push(_ext);
      }
    }
  }

  collectImplements(elem, allImplementsSet, allImplements) {
    var _impls = this.getSuperInterfaces(elem);
    for (var i = 0; i < _impls.length; i++) {
      var _impl = _impls[i];
      this.collectImplements(_impl, allImplementsSet, allImplements);
      if (!allImplementsSet.has(_impl)) {
        allImplementsSet.add(_impl);
        allImplements.push(_impl);
      }
    }
  }

  getType(elem, imports, curPackage) {
    var _type = "void";
    var typeElem = null;

    if (elem instanceof type.UMLAssociationEnd) {
      if (
        elem.reference instanceof type.UMLModelElement &&
        elem.reference.name.length > 0
      ) {
        typeElem = elem.reference;
         
        _type = getElemPath(typeElem, imports, curPackage);
      }
    } else {
      if (
        elem.type instanceof type.UMLModelElement &&
        elem.type.name.length > 0
      ) {
        typeElem = elem.type;
         
        _type = getElemPath(typeElem, imports, curPackage);
      } else if (typeof elem.type === "string" && elem.type.length > 0) {
        _type = elem.type;
      }
    }

    if (elem.multiplicity) {
      if (["0..*", "1..*", "*"].includes(elem.multiplicity.trim())) {
        if (elem.isOrdered === true) {
          _type = "List<" + _type + ">";
        } else {
          _type = "Set<" + _type + ">";
        }
      } else if (
        elem.multiplicity !== "1" &&
        elem.multiplicity.match(/^\d+$/)
      ) {
         
        _type += "[]";
      }
    }
    return _type;
  }

  writeDoc(codeWriter, text, options, imports, curPackage) {}

  writePackageDeclaration(codeWriter, elem, options, imports, curPackage) {
    var packagePath = null;
    if (elem._parent) {
      packagePath = elem._parent
        .getPath(this.baseModel)
        .map(function (e) {
          return e.name;
        })
        .join(".");
    }
    if (packagePath) {
      codeWriter.writeLine("package " + packagePath + ";");
    }
  }

  writeConstructor(codeWriter, elem, options, imports, curPackage) {
    if (elem.name.length > 0) {
      var terms = [];
       
      this.writeDoc(
        codeWriter,
        "Default constructor",
        options,
        imports,
        curPackage,
      );
       
      var visibility = this.getVisibility(elem);
      if (visibility) {
        terms.push(visibility);
      }
      terms.push(elem.name + "()");
      codeWriter.writeLine(terms.join(" ") + " {");
      codeWriter.writeLine("}");
    }
  }

  writeMemberVariable(codeWriter, elem, options, imports, curPackage) {
    if (elem.name.length > 0) {
      var terms = [];
       
      this.writeDoc(
        codeWriter,
        elem.documentation,
        options,
        imports,
        curPackage,
      );
       
      var _modifiers = this.getModifiers(elem);
      if (_modifiers.length > 0) {
        terms.push(_modifiers.join(" "));
      }
       
      terms.push(this.getType(elem, imports, curPackage));
       
      terms.push(elem.name);
       
      if (elem.defaultValue && elem.defaultValue.length > 0) {
        terms.push("= " + elem.defaultValue);
      }
      codeWriter.writeLine(terms.join(" ") + ";");
    }
  }

  writeMethod(
    codeWriter,
    elem,
    owner,
    options,
    skipBody,
    skipParams,
    declaredBy,
    imports,
    curPackage,
  ) {
    if (elem.name.length > 0) {
      var terms = [];
      var params = elem.getNonReturnParameters();
      var returnParam = elem.getReturnParameter();

      var doc = elem.documentation.trim();

      var i;
      var lines = doc.split("\n");
      doc = "";
      for (let i = 0, len = lines.length; i < len; i++) {
        if (
          lines[i].lastIndexOf("@param", 0) !== 0 &&
          lines[i].lastIndexOf("@return", 0) !== 0
        ) {
          doc += "\n" + lines[i];
        }
      }

      params.forEach(function (param) {
        doc += "\n@param " + param.name + " " + param.documentation;
      });
      if (returnParam) {
        doc += "\n@return " + returnParam.documentation;
      }
      this.writeDoc(codeWriter, doc, options, imports, curPackage);

      var _modifiers = this.getModifiers(elem);
      if (_modifiers.length > 0) {
        terms.push(_modifiers.join(" "));
      }

      if (returnParam) {
        terms.push(this.getType(returnParam, imports, curPackage));
      } else {
        if (elem.name === owner.name) {
           
        } else {
          terms.push("void");
        }
      }

      var paramTerms = [];
      if (!skipParams) {
        var len;
        for (i = 0, len = params.length; i < len; i++) {
          var p = params[i];
          var s = this.getType(p, imports, curPackage) + " " + p.name;
          if (p.isReadOnly === true) {
            s = "final " + s;
          }
          paramTerms.push(s);
        }
      }
      terms.push(elem.name + "(" + paramTerms.join(", ") + ")");

      if (skipBody === true || _modifiers.includes("abstract")) {
        codeWriter.writeLine(terms.join(" ") + ";");
      } else {
        codeWriter.writeLine(terms.join(" ") + " {");
        codeWriter.indent();

        if (returnParam) {
          var returnType = this.getType(returnParam, imports, curPackage);
          if (returnType === "boolean") {
            codeWriter.writeLine("return false;");
          } else if (
            returnType === "int" ||
            returnType === "long" ||
            returnType === "short" ||
            returnType === "byte"
          ) {
            codeWriter.writeLine("return 0;");
          } else if (returnType === "float") {
            codeWriter.writeLine("return 0.0f;");
          } else if (returnType === "double") {
            codeWriter.writeLine("return 0.0d;");
          } else if (returnType === "char") {
            codeWriter.writeLine('return "0";');
          } else if (returnType === "String") {
            codeWriter.writeLine('return "";');
          } else {
            codeWriter.writeLine("return null;");
          }
        }

        codeWriter.outdent();
        codeWriter.writeLine("}");
      }
    }
  }

  writeClass(codeWriter, elem, options, imports, curPackage) {
    var i, len;
    var terms = [];

    var doc = elem.documentation.trim();
    if (
      app.project.getProject().author &&
      app.project.getProject().author.length > 0
    ) {
      doc += "\n@author " + app.project.getProject().author;
    }
    this.writeDoc(codeWriter, doc, options, imports, curPackage);

    var _modifiers = this.getModifiers(elem);
    if (
      _modifiers.includes("abstract") !== true &&
      elem.operations.some(function (op) {
        return op.isAbstract === true;
      })
    ) {
      _modifiers.push("abstract");
    }
    if (_modifiers.length > 0) {
      terms.push(_modifiers.join(" "));
    }

    terms.push("class");
    terms.push(elem.name);

    var _extends = this.getSuperClasses(elem);
    if (_extends.length > 0) {
      terms.push("extends " + getElemPath(_extends[0], imports, curPackage));
    }

    var _implements = this.getSuperInterfaces(elem);
    if (_implements.length > 0) {
      terms.push(
        "implements " +
          _implements
            .map(function (e) {
              return getElemPath(e, imports, curPackage);
            })
            .join(", "),
      );
    }
    codeWriter.writeLine(terms.join(" ") + " {");
    codeWriter.writeLine();
    codeWriter.indent();

    this.writeConstructor(codeWriter, elem, options, imports, curPackage);
    codeWriter.writeLine();

    for (i = 0, len = elem.attributes.length; i < len; i++) {
      this.writeMemberVariable(
        codeWriter,
        elem.attributes[i],
        options,
        imports,
        curPackage,
      );
      codeWriter.writeLine();
    }

    var associations = app.repository.getRelationshipsOf(elem, function (rel) {
      return rel instanceof type.UMLAssociation;
    });
    for (let i = 0, len = associations.length; i < len; i++) {
      var asso = associations[i];
      if (
        asso.end1.reference === elem &&
        asso.end2.navigable !== "notNavigable"
      ) {
        this.writeMemberVariable(
          codeWriter,
          asso.end2,
          options,
          imports,
          curPackage,
        );
        codeWriter.writeLine();
      }
      if (
        asso.end2.reference === elem &&
        asso.end1.navigable !== "notNavigable"
      ) {
        this.writeMemberVariable(
          codeWriter,
          asso.end1,
          options,
          imports,
          curPackage,
        );
        codeWriter.writeLine();
      }
    }

    for (i = 0, len = elem.operations.length; i < len; i++) {
      this.writeMethod(
        codeWriter,
        elem.operations[i],
        elem,
        options,
        false,
        false,
        elem,
        imports,
        curPackage,
      );
      codeWriter.writeLine();
    }

    if (_extends.length > 0) {
      for (i = 0, len = _extends[0].operations.length; i < len; i++) {
        var _modifiers2 = this.getModifiers(_extends[0].operations[i]);
        if (_modifiers2.includes("abstract") === true) {
          this.writeMethod(
            codeWriter,
            _extends[0].operations[i],
            elem,
            options,
            false,
            false,
            _extends[0],
            imports,
            curPackage,
          );
          codeWriter.writeLine();
        }
      }
    }

    var _allExtendsSet = new Set();
    var _allExtends = [];
    this.collectExtends(elem, _allExtendsSet, _allExtends);

    var _allImplementsSet = new Set();
    var _allImplements = [];
    if (_allExtends.length > 0) {
      for (i = 0, len = _allExtends.length; i < len; i++) {
        this.collectImplements(
          _allExtends[i],
          _allImplementsSet,
          _allImplements,
        );
      }
    }

    _allImplements.splice(0, _allImplements.length);
    this.collectImplements(elem, _allImplementsSet, _allImplements);

    for (var j = 0; j < _allImplements.length; j++) {
      for (i = 0, len = _allImplements[j].operations.length; i < len; i++) {
        this.writeMethod(
          codeWriter,
          _allImplements[j].operations[i],
          elem,
          options,
          false,
          false,
          _allImplements[j],
          imports,
          curPackage,
        );
        codeWriter.writeLine();
      }
    }

    for (i = 0, len = elem.ownedElements.length; i < len; i++) {
      var def = elem.ownedElements[i];
      if (def instanceof type.UMLClass) {
        if (def.stereotype === "annotationType") {
          this.writeAnnotationType(
            codeWriter,
            def,
            options,
            imports,
            curPackage,
          );
        } else {
          this.writeClass(codeWriter, def, options, imports, curPackage);
        }
        codeWriter.writeLine();
      } else if (def instanceof type.UMLInterface) {
        this.writeInterface(codeWriter, def, options, imports, curPackage);
        codeWriter.writeLine();
      } else if (def instanceof type.UMLEnumeration) {
        this.writeEnum(codeWriter, def, options, imports, curPackage);
        codeWriter.writeLine();
      }
    }

    codeWriter.outdent();
    codeWriter.writeLine("}");
  }

  writeInterface(codeWriter, elem, options, imports, curPackage) {
    var i, len;
    var terms = [];

    this.writeDoc(codeWriter, elem.documentation, options, imports, curPackage);

    var visibility = this.getVisibility(elem);
    if (visibility) {
      terms.push(visibility);
    }

    terms.push("interface");
    terms.push(elem.name);

    var _extends = this.getSuperClasses(elem);
    if (_extends.length > 0) {
      terms.push(
        "extends " +
          _extends
            .map(function (e) {
              return getElemPath(e, imports, curPackage);
            })
            .join(", "),
      );
    }
    codeWriter.writeLine(terms.join(" ") + " {");
    codeWriter.writeLine();
    codeWriter.indent();

    for (i = 0, len = elem.attributes.length; i < len; i++) {
      this.writeMemberVariable(
        codeWriter,
        elem.attributes[i],
        options,
        imports,
        curPackage,
      );
      codeWriter.writeLine();
    }
     
    var associations = app.repository.getRelationshipsOf(elem, function (rel) {
      return rel instanceof type.UMLAssociation;
    });
    for (i = 0, len = associations.length; i < len; i++) {
      var asso = associations[i];
      if (
        asso.end1.reference === elem &&
        asso.end2.navigable !== "notNavigable"
      ) {
        this.writeMemberVariable(
          codeWriter,
          asso.end2,
          options,
          imports,
          curPackage,
        );
        codeWriter.writeLine();
      }
      if (
        asso.end2.reference === elem &&
        asso.end1.navigable !== "notNavigable"
      ) {
        this.writeMemberVariable(
          codeWriter,
          asso.end1,
          options,
          imports,
          curPackage,
        );
        codeWriter.writeLine();
      }
    }

    for (i = 0, len = elem.operations.length; i < len; i++) {
      this.writeMethod(
        codeWriter,
        elem.operations[i],
        elem,
        options,
        true,
        false,
        elem,
        imports,
        curPackage,
      );
      codeWriter.writeLine();
    }

    for (i = 0, len = elem.ownedElements.length; i < len; i++) {
      var def = elem.ownedElements[i];
      if (def instanceof type.UMLClass) {
        if (def.stereotype === "annotationType") {
          this.writeAnnotationType(
            codeWriter,
            def,
            options,
            imports,
            curPackage,
          );
        } else {
          this.writeClass(codeWriter, def, options, imports, curPackage);
        }
        codeWriter.writeLine();
      } else if (def instanceof type.UMLInterface) {
        this.writeInterface(codeWriter, def, options, imports, curPackage);
        codeWriter.writeLine();
      } else if (def instanceof type.UMLEnumeration) {
        this.writeEnum(codeWriter, def, options, imports, curPackage);
        codeWriter.writeLine();
      }
    }

    codeWriter.outdent();
    codeWriter.writeLine("}");
  }

  writeEnum(codeWriter, elem, options, imports, curPackage) {
    var i, len;
    var terms = [];
     
    this.writeDoc(codeWriter, elem.documentation, options, imports, curPackage);

    var visibility = this.getVisibility(elem);
    if (visibility) {
      terms.push(visibility);
    }
     
    terms.push("enum");
    terms.push(elem.name);

    codeWriter.writeLine(terms.join(" ") + " {");
    codeWriter.indent();

    for (i = 0, len = elem.literals.length; i < len; i++) {
      codeWriter.writeLine(
        elem.literals[i].name + (i < elem.literals.length - 1 ? "," : ""),
      );
    }

    codeWriter.outdent();
    codeWriter.writeLine("}");
  }

  writeAnnotationType(codeWriter, elem, options, imports, curPackage) {
    var i, len;
    var terms = [];

    var doc = elem.documentation.trim();
    if (
      app.project.getProject().author &&
      app.project.getProject().author.length > 0
    ) {
      doc += "\n@author " + app.project.getProject().author;
    }
    this.writeDoc(codeWriter, doc, options, imports, curPackage);

    var _modifiers = this.getModifiers(elem);
    if (
      _modifiers.includes("abstract") !== true &&
      elem.operations.some(function (op) {
        return op.isAbstract === true;
      })
    ) {
      _modifiers.push("abstract");
    }
    if (_modifiers.length > 0) {
      terms.push(_modifiers.join(" "));
    }

    terms.push("@interface");
    terms.push(elem.name);

    codeWriter.writeLine(terms.join(" ") + " {");
    codeWriter.writeLine();
    codeWriter.indent();

    for (i = 0, len = elem.attributes.length; i < len; i++) {
      this.writeMemberVariable(
        codeWriter,
        elem.attributes[i],
        options,
        imports,
        curPackage,
      );
      codeWriter.writeLine();
    }

    for (i = 0, len = elem.operations.length; i < len; i++) {
      this.writeMethod(
        codeWriter,
        elem.operations[i],
        elem,
        options,
        true,
        true,
        elem,
        imports,
        curPackage,
      );
      codeWriter.writeLine();
    }

    var _extends = this.getSuperClasses(elem);
    if (_extends.length > 0) {
      for (i = 0, len = _extends[0].operations.length; i < len; i++) {
        _modifiers = this.getModifiers(_extends[0].operations[i]);
        if (_modifiers.includes("abstract") === true) {
          this.writeMethod(
            codeWriter,
            _extends[0].operations[i],
            elem,
            options,
            false,
            false,
            _extends[0],
            imports,
            curPackage,
          );
          codeWriter.writeLine();
        }
      }
    }

    for (i = 0, len = elem.ownedElements.length; i < len; i++) {
      var def = elem.ownedElements[i];
      if (def instanceof type.UMLClass) {
        if (def.stereotype === "annotationType") {
          this.writeAnnotationType(
            codeWriter,
            def,
            options,
            imports,
            curPackage,
          );
        } else {
          this.writeClass(codeWriter, def, options, imports, curPackage);
        }
        codeWriter.writeLine();
      } else if (def instanceof type.UMLInterface) {
        this.writeInterface(codeWriter, def, options, imports, curPackage);
        codeWriter.writeLine();
      } else if (def instanceof type.UMLEnumeration) {
        this.writeEnum(codeWriter, def, options, imports, curPackage);
        codeWriter.writeLine();
      }
    }

    codeWriter.outdent();
    codeWriter.writeLine("}");
  }
}

function generate(baseModel, basePath, options) {
  var javaCodeGenerator = new JavaCodeGenerator(baseModel, basePath);
  javaCodeGenerator.generate(baseModel, basePath, options, null);
}

exports.generate = generate;
