package com.goru.web

import android.app.*
import android.os.Bundle
import android.graphics.Color
import android.view.*
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import android.content.*
import android.text.InputType

class MainActivity : Activity() {
 private val prefs by lazy { getSharedPreferences("goru", MODE_PRIVATE) }
 private val tabs = mutableListOf<WebView>()
 private var current = 0
 private lateinit var root: LinearLayout
 private lateinit var address: EditText
 private lateinit var pages: FrameLayout
 private lateinit var status: TextView
 private val bg = Color.rgb(17,19,24)
 private val panel = Color.rgb(29,32,40)
 private val accent = Color.rgb(73,150,255)
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); window.statusBarColor=bg; window.navigationBarColor=bg; buildUi(); addTab() }
 private fun buildUi() {
  root=LinearLayout(this).apply { orientation=1; setBackgroundColor(bg) }
  val bar=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; setPadding(12,10,12,10); gravity=Gravity.CENTER_VERTICAL }
  bar.addView(TextView(this).apply { text="GORU WEB"; setTextColor(Color.WHITE); textSize=18f; setTypeface(null,1) }, LinearLayout.LayoutParams(0,-2,1f))
  bar.addView(btn("＋"){ addTab() }); bar.addView(btn("▦"){ showTabs() }); bar.addView(btn("⋮"){ showMenu() })
  root.addView(bar)
  address=EditText(this).apply { setSingleLine(true); textSize=14f; setTextColor(Color.WHITE); setHintTextColor(0xff9ba3b4.toInt()); hint="Search or enter address"; setPadding(14,8,14,8); setBackgroundColor(panel); imeOptions=EditorInfo.IME_ACTION_GO; inputType=InputType.TYPE_TEXT_VARIATION_URI; setOnEditorActionListener { _,a,_ -> if(a==EditorInfo.IME_ACTION_GO){navigate(text.toString());true}else false } }
  root.addView(address,LinearLayout.LayoutParams(-1,48).apply { setMargins(10,0,10,8) })
  pages=FrameLayout(this); root.addView(pages,LinearLayout.LayoutParams(-1,0,1f))
  status=TextView(this).apply { text="HOME  •  Open a website above"; setTextColor(0xffaab2c2.toInt()); gravity=Gravity.CENTER; textSize=15f }
  pages.addView(status)
  setContentView(root)
 }
 private fun btn(t:String, action:()->Unit)=TextView(this).apply { text=t; textSize=23f; gravity=Gravity.CENTER; setTextColor(accent); setPadding(12,4,12,4); setOnClickListener{action()} }
 private fun addTab() {
  val w=WebView(this); w.setBackgroundColor(Color.WHITE); w.settings.javaScriptEnabled=true; w.settings.domStorageEnabled=true; w.settings.loadsImagesAutomatically=true; w.webViewClient=WebViewClient()
  tabs.add(w); current=tabs.lastIndex; pages.removeAllViews(); pages.addView(w,FrameLayout.LayoutParams(-1,-1))
  val d=prefs.getString("default_address","") ?: ""; if(d.isNotBlank()) w.loadUrl(normalize(d)) else { status.visibility=View.VISIBLE; w.visibility=View.GONE }
  if(d.isNotBlank()) status.visibility=View.GONE
 }
 private fun navigate(s:String) { if(tabs.isEmpty()) addTab(); val url=normalize(s); status.visibility=View.GONE; tabs[current].visibility=View.VISIBLE; tabs[current].loadUrl(url); address.setText(url) }
 private fun normalize(s:String):String { val v=s.trim(); if(v.isEmpty()) return "about:blank"; return if(v.contains(" ") || (!v.contains(".") && !v.startsWith("http"))) "https://www.google.com/search?q="+java.net.URLEncoder.encode(v,"UTF-8") else if(v.startsWith("http://")||v.startsWith("https://")) v else "https://$v" }
 private fun showTabs(){ val labels=tabs.indices.map{"TAB ${it+1}"}.toTypedArray(); AlertDialog.Builder(this).setTitle("TABS").setItems(labels){_,i-> current=i; pages.removeAllViews(); pages.addView(tabs[i],FrameLayout.LayoutParams(-1,-1)); status.visibility=View.GONE; address.setText(tabs[i].url ?: "") }.setPositiveButton("NEW TAB"){_,_->addTab()}.setNegativeButton("CLOSE CURRENT"){_,_-> if(tabs.size>1){tabs.removeAt(current).destroy();current=0;pages.removeAllViews();pages.addView(tabs[current]);}else{tabs[0].loadUrl("about:blank");status.visibility=View.VISIBLE}}.show() }
 private fun showMenu(){ val items=arrayOf("Settings","Refresh","Back","Forward","Desktop mode"); AlertDialog.Builder(this).setTitle("GORU WEB").setItems(items){_,i-> when(i){0->settings();1->tabs.getOrNull(current)?.reload();2->tabs.getOrNull(current)?.let{if(it.canGoBack())it.goBack()};3->tabs.getOrNull(current)?.let{if(it.canGoForward())it.goForward()};4->tabs.getOrNull(current)?.let{it.settings.userAgentString=if(it.settings.userAgentString.contains("Mobile")) it.settings.userAgentString.replace("Mobile","XMobile") else it.settings.userAgentString.replace("XMobile","Mobile");it.reload()} } }.show() }
 private fun settings(){ val input=EditText(this).apply{hint="https://example.com";setText(prefs.getString("default_address",""));setTextColor(Color.WHITE)}; val box=LinearLayout(this).apply{setPadding(22,8,22,8);addView(input)}; AlertDialog.Builder(this).setTitle("DEFAULT ADDRESS").setView(box).setPositiveButton("SAVE"){_,_->prefs.edit().putString("default_address",input.text.toString().trim()).apply();Toast.makeText(this,"Default address saved",Toast.LENGTH_SHORT).show()}.setNegativeButton("CANCEL",null).show() }
 override fun onBackPressed(){ val w=tabs.getOrNull(current); if(w!=null&&w.canGoBack())w.goBack() else super.onBackPressed() }
 override fun onDestroy(){tabs.forEach{it.destroy()};super.onDestroy()}
}
