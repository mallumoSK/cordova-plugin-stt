## Before usage load (only once)
```js
window.stt = function(callback, fallback) {
    cordova.exec(callback, fallback, "SpeechToText", "stt", [0]);
};
```
## USAGE
```js
window.stt(
	function(resp){
		console.log(resp)
	},
	function(err){
		console.log("stt-error ->" + err)
	});
```
