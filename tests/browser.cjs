const {chromium}=require("playwright");
const {spawn}=require("node:child_process");
const assert=require("node:assert/strict");
const cp=["out","src/main/resources","lib/*"].join(require("path").delimiter);
const server=spawn("java",["-Dport=18738","-cp",cp,"holm.Main"],{
 env:{...process.env,HOLM_URL:"jdbc:h2:mem:webtest;MODE=MySQL;NON_KEYWORDS=OPERATOR,USER,KEY,VALUE",HOLM_USER:"sa",HOLM_PASSWORD:""},
 stdio:["ignore","pipe","inherit"]
});
(async()=>{
 let browser;
 try{
  await new Promise((resolve,reject)=>{server.stdout.once("data",resolve);server.once("exit",()=>reject(Error("Server stopped")));});
  browser=await chromium.launch({executablePath:process.env.CHROME_PATH||undefined,headless:true});
  const page=await browser.newPage({viewport:{width:1360,height:860}});
  page.setDefaultTimeout(7500);
  const errors=[];
  page.on("pageerror",e=>errors.push(e.message));
  const ready=()=>page.waitForFunction(()=>!busy);
  const act=async a=>{
    await ready();
    await page.locator('[data-act="'+a+'"]').first().click();
    await ready();
  };
  const wait=t=>page.getByText(t,{exact:true}).first().waitFor();
  await page.goto("http://127.0.0.1:18738/");
  await page.locator("#plan").waitFor();
  await page.screenshot({path:"out/form.png",fullPage:true});
  await page.fill('[name=maxAltitude]',"140");
  await page.click("#plan button.primary");
  await wait("Flight plan rejected");
  await act("revise");
  assert.equal(await page.inputValue('[name=maxAltitude]'),"140");
  await page.fill('[name=maxAltitude]',"85");
  await page.click("#plan button.primary");
  await wait("Flight approved");
  await act("NORMAL");
  await wait("On route");
  await act("OFF");
  await act("ack");
  await wait("ACKNOWLEDGED");
  await page.screenshot({path:"out/map.png",fullPage:true});
  await act("NORMAL");await act("resolve");
  await wait("No active alerts.");
  await act("SILENT");
  await page.locator('[data-act=ack]').waitFor({timeout:17000});
  await act("ack");await act("land");
  await page.locator('button[value=land]').click();
  await page.getByText(/Landing ordered. Incident/).waitFor();
  await ready();
  await act("all");
  await wait("RESOLVED");
  await page.selectOption("#role","operator");
  await wait("COMPLETED");
  await page.setViewportSize({width:390,height:825});
  await act("form");
  await page.locator("#plan").waitFor();
  assert(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth));
  assert.deepEqual(errors,[]);
  console.log("PASS UI: rejection, revision, approval, launch, deviation, acknowledgment, recovery, silence, landing, history, mobile width.");
 }finally{if(browser)await browser.close();server.kill();}
})().catch(e=>{console.error(e);process.exitCode=1});
