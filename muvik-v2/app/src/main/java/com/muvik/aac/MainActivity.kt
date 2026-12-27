package com.muvik.aac
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.content.DialogInterface
import android.hardware.biometrics.BiometricPrompt
import java.util.concurrent.Executor
import android.os.Build
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.View
import android.view.WindowInsets
import android.graphics.Color
import android.util.Base64
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
 private lateinit var web: WebView
 private var tts: TextToSpeech?=null
 private var ready=false
 private var chooser: ValueCallback<Array<Uri>>?=null
 private val request=4102
 private val backupRequest=4103
 private var pendingBackup:ByteArray?=null
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(226,238,255)
  window.navigationBarColor=Color.rgb(226,238,255)
  window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
  if(Build.VERSION.SDK_INT>=26) window.decorView.systemUiVisibility=window.decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
  tts=TextToSpeech(this,this)
  web=WebView(this)
  web.setOnApplyWindowInsetsListener { view, insets ->
   val top:Int
   val bottom:Int
   if(Build.VERSION.SDK_INT>=30){
    val bars=insets.getInsets(WindowInsets.Type.systemBars())
    top=bars.top
    bottom=bars.bottom
   }else{
    @Suppress("DEPRECATION")
    val legacyTop=insets.systemWindowInsetTop
    @Suppress("DEPRECATION")
    val legacyBottom=insets.systemWindowInsetBottom
    top=legacyTop
    bottom=legacyBottom
   }
   view.setPadding(0,top,0,bottom)
   insets
  }
  web.settings.javaScriptEnabled=true
  web.settings.domStorageEnabled=true
  web.settings.allowFileAccess=true
  web.settings.allowContentAccess=true
  web.webViewClient=WebViewClient()
  web.webChromeClient=object:WebChromeClient(){
   override fun onShowFileChooser(v:WebView,cb:ValueCallback<Array<Uri>>,p:FileChooserParams):Boolean{
    chooser?.onReceiveValue(null)
    chooser=cb
    return try{
     val intent=p.createIntent().apply{addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)}
     startActivityForResult(intent,request)
     true
    }catch(first:Exception){
     try{
      val types=p.acceptTypes.filter{it.isNotBlank()}.flatMap{it.split(",")}.distinct().toTypedArray()
      val fallback=Intent(Intent.ACTION_GET_CONTENT).apply{
       addCategory(Intent.CATEGORY_OPENABLE)
       type=if(types.size==1)types[0] else "*/*"
       if(types.size>1)putExtra(Intent.EXTRA_MIME_TYPES,types)
       addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      startActivityForResult(fallback,request)
      true
     }catch(second:Exception){
      chooser?.onReceiveValue(null)
      chooser=null
      web.post{web.evaluateJavascript("toast('Не вдалося відкрити галерею. Спробуй ще раз.')",null)}
      false
     }
    }
   }
  }
  web.addJavascriptInterface(Voice(),"AndroidTTS")
  setContentView(web)
  web.loadUrl("file:///android_asset/index.html")
 }
 @Deprecated("Deprecated in Android API")
 override fun onActivityResult(code:Int,result:Int,data:Intent?){
  super.onActivityResult(code,result,data)
  if(code==backupRequest){
   val uri=if(result==Activity.RESULT_OK)data?.data else null
   if(uri!=null){try{contentResolver.openOutputStream(uri)?.use{it.write(pendingBackup?:byteArrayOf())};web.evaluateJavascript("toast('Резервну копію збережено')",null)}catch(e:Exception){web.evaluateJavascript("toast('Не вдалося зберегти копію')",null)}}
   pendingBackup=null;return
  }
  if(code==request){
   val parsed=if(result==Activity.RESULT_OK)WebChromeClient.FileChooserParams.parseResult(result,data) else null
   val fallback=if(result==Activity.RESULT_OK){data?.clipData?.let{clip->Array(clip.itemCount){i->clip.getItemAt(i).uri}}?:data?.data?.let{arrayOf(it)}}else null
   val uris=parsed?:fallback
   uris?.forEach{uri->try{contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){}}
   chooser?.onReceiveValue(uris)
   chooser=null
  }
 }
 override fun onInit(status:Int){ready=status==TextToSpeech.SUCCESS;if(ready)tts?.language=Locale.forLanguageTag("uk-UA")}
 inner class Voice{
  @JavascriptInterface fun authenticateBiometric(){
   runOnUiThread{
    if(Build.VERSION.SDK_INT<28){web.evaluateJavascript("window.onBiometricResult(false)",null);return@runOnUiThread}
    try{
     var delivered=false
     val executor=Executor{command->runOnUiThread{command.run()}}
     fun finish(ok:Boolean){if(!delivered){delivered=true;web.evaluateJavascript("window.onBiometricResult($ok)",null)}}
     val prompt=BiometricPrompt.Builder(this@MainActivity)
      .setTitle("Muvik")
      .setSubtitle("Підтвердь вхід у редагування")
      .setNegativeButton("Ввести PIN",executor,DialogInterface.OnClickListener{_,_->finish(false)})
      .build()
     prompt.authenticate(CancellationSignal(),executor,object:BiometricPrompt.AuthenticationCallback(){
      override fun onAuthenticationSucceeded(result:BiometricPrompt.AuthenticationResult){finish(true)}
      override fun onAuthenticationError(errorCode:Int,errString:CharSequence){finish(false)}
     })
    }catch(e:Exception){web.evaluateJavascript("window.onBiometricResult(false)",null)}
   }
  }
  @JavascriptInterface fun speak(text:String,language:String,pitch:String,rate:String,volume:String){
   runOnUiThread{
    val engine=tts?:return@runOnUiThread
    if(!ready||text.isBlank())return@runOnUiThread
    val tag=when(language){"uk"->"uk-UA";"pl"->"pl-PL";"en"->"en-US";"de"->"de-DE";"fr"->"fr-FR";"es"->"es-ES";"it"->"it-IT";"cs"->"cs-CZ";"sk"->"sk-SK";else->language}
    val result=engine.setLanguage(Locale.forLanguageTag(tag))
    if(result==TextToSpeech.LANG_MISSING_DATA||result==TextToSpeech.LANG_NOT_SUPPORTED){web.evaluateJavascript("toast('Для цієї мови немає голосу. Встанови її в налаштуваннях синтезу мовлення Android.')",null);return@runOnUiThread}
    engine.setPitch(pitch.toFloatOrNull()?.coerceIn(.5f,2f)?:1f)
    engine.setSpeechRate(rate.toFloatOrNull()?.coerceIn(.6f,1.4f)?:1f)
    val params=Bundle().apply{putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,volume.toFloatOrNull()?.coerceIn(0f,1f)?:1f)}
    engine.speak(text,TextToSpeech.QUEUE_FLUSH,params,"muvik")
   }
  }
  @JavascriptInterface fun saveBackup(encoded:String){
   try{val bytes=Base64.decode(encoded,Base64.DEFAULT);runOnUiThread{pendingBackup=bytes;val intent=Intent(Intent.ACTION_CREATE_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="application/json";putExtra(Intent.EXTRA_TITLE,"Muvik-backup.json")};startActivityForResult(intent,backupRequest)}}catch(e:Exception){runOnUiThread{web.evaluateJavascript("toast('Не вдалося створити копію')",null)}}
  }
  @JavascriptInterface fun installVoiceData(){runOnUiThread{try{startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA))}catch(e:Exception){web.evaluateJavascript("toast('Відкрий налаштування Android: Синтез мовлення')",null)}}}
  @JavascriptInterface fun exitApp(){runOnUiThread{finish()}}
 }
 @Deprecated("Deprecated in Android API")
 override fun onBackPressed(){if(::web.isInitialized)web.evaluateJavascript("handleSystemBack()",null)else super.onBackPressed()}
 override fun onDestroy(){chooser?.onReceiveValue(null);chooser=null;if(::web.isInitialized)web.destroy();tts?.stop();tts?.shutdown();super.onDestroy()}
}