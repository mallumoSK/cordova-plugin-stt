package sk.baris.plugin;

import android.app.Activity;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.util.Log;
import java.util.ArrayList;
import java.util.Locale;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONException;

/**
* This class echoes a string called from JavaScript.
*/
public class SpeechToText extends CordovaPlugin {

   
    // Unique request code to identify our Intent's result
    private static final int SPEECH_RECOGNITION_REQUEST_CODE = 101;
    private CallbackContext callbackContext;

    /**
     * The main entry point for all JavaScript calls to this plugin.
     * This method is executed on the main thread.
     */
    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        // Store the CallbackContext so we can use it later in onActivityResult
        this.callbackContext = callbackContext;

        if ("stt".equals(action)) {
            // Prepare the Intent for speech recognition
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now..."); // Optional: prompt message
            // This is the crucial part:
            // 1. We tell Cordova to start the activity for a result.
            // 2. We pass `this` as the plugin instance, so Cordova knows to send the result back here.
            this.cordova.startActivityForResult(this, intent, SPEECH_RECOGNITION_REQUEST_CODE);

            // We must return true to indicate that the plugin will be providing a result asynchronously
            return true;
        }

        // Return false for any unsupported action
        return false;
    }

    /**
     * This method is called by Cordova when an activity launched by the plugin returns a result.
     * This method is where you handle the onActivityResult callback from the Android framework.
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        // Check if the request code matches the one we used to launch the activity
        if (requestCode == SPEECH_RECOGNITION_REQUEST_CODE) {
            // Check if the activity succeeded
            if (resultCode == Activity.RESULT_OK && data != null) {
                // Get the list of recognized text results
                ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (results != null && !results.isEmpty()) {
                    // Get the best match (the first item in the list)
                    String recognizedText = results.get(0);
                    Log.d("SpeechRecognizerPlugin", "Recognized text: " + recognizedText);
                    // Send the result back to JavaScript via the success callback
                    callbackContext.success(recognizedText);
                } else {
                    Log.d("SpeechRecognizerPlugin", "No speech recognized.");
                    callbackContext.error("No speech recognized");
                }
            } else if (resultCode == Activity.RESULT_CANCELED) {
                // User cancelled the operation
                Log.d("SpeechRecognizerPlugin", "User cancelled speech recognition.");
                callbackContext.error("User cancelled");
            } else {
                // Handle any other result code (e.g., error)
                Log.d("SpeechRecognizerPlugin", "Speech recognition failed with result code: " + resultCode);
                callbackContext.error("Speech recognition failed");
            }
        }
    }
}
