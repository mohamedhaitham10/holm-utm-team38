// Headless host for the original StarUML Java extension. Only the holm design model is emitted.
const fs=require('fs'), path=require('path');
const project=JSON.parse(fs.readFileSync('model/HOLM_D5.mdj','utf8'));
const root=project.ownedElements.find(x=>x.name==='holm');
const models=new Map(), relations=[];
class Element {
    getNonReturnParameters(){return this.parameters.filter(p=>p.direction!=='return')}
    getReturnParameter(){return this.parameters.find(p=>p.direction==='return')}
    getPath(base){return this===base?[this]:[...this._parent.getPath(base),this]}
}
Object.assign(Element,{VK_PUBLIC:'public',VK_PRIVATE:'private',VK_PROTECTED:'protected'});
global.type={UMLModelElement:Element,UMLBehavioralFeature:{CCK_CONCURRENT:'concurrent'}};
for(const k of ['UMLClass','UMLPackage','UMLInterface','UMLEnumeration','UMLAssociationEnd','UMLGeneralization','UMLAssociation','UMLInterfaceRealization'])
    type[k]=class extends Element {};
type.UMLModel=type.UMLPackage;
function load(x) {
    if (!x || typeof x!=='object') return;
    Object.values(x).forEach(load);
    if(!x._id)return;
    Object.setPrototypeOf(x,(type[x._type]||Element).prototype);
    models.set(x._id,x); x.documentation??=''; x.name??='';
    for (const prop of ['attributes','operations','parameters','ownedElements','literals']) x[prop]??=[];
    if(x._type==='UMLAssociation')relations.push(x);
    if(x._type==='UMLAssociationEnd' && x.navigable==='unspecified')x.navigable='notNavigable';
    if(x.name && !/^[A-Za-z_$][\w$]*$/.test(x.name) && ['UMLPackage','UMLClass','UMLEnumeration','UMLInterface','UMLModel'].includes(x._type))throw Error(x.name);
}
load(root);
for(const x of models.values())for(const [k,v] of Object.entries(x))if(v?.$ref)x[k]=models.get(v.$ref);
global.app={project:{getProject:()=>project},repository:{
    getRelationshipsOf:(x,p)=>relations.filter(a=>(a.end1.reference===x||a.end2.reference===x)&&p(a))
}};
const out=process.argv[2]||'skeleton'; fs.mkdirSync(out,{recursive:true});
require('./staruml/code-generator').generate(root,path.resolve(out),{indentSpaces:4,javaDoc:false});
console.log('StarUML Java '+require('./staruml/package.json').version+' generated skeleton/ from '+root.name);


