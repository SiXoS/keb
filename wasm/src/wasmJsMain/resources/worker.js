
console.log("hello from worker")

onmessage = (e) => {
  postMessage("done!");
}