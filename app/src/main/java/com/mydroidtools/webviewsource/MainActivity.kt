package com.mydroidtools.webviewsource

import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Comment
import org.jsoup.nodes.DataNode
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.regex.Pattern
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class MainActivity : AppCompatActivity() {

    private val defaultClient = OkHttpClient()
    private lateinit var unsafeClient: OkHttpClient
    
    // 儲存當前的 HTML 結構與摺疊狀態
    private var currentDocument: Document? = null
    private val collapsedElements = mutableSetOf<Element>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        unsafeClient = createUnsafeOkHttpClient()

        val urlEditText = findViewById<EditText>(R.id.urlEditText)
        val loadButton = findViewById<Button>(R.id.loadButton)
        val sourceTextView = findViewById<TextView>(R.id.sourceTextView)
        val ignoreSslCheckBox = findViewById<CheckBox>(R.id.ignoreSslCheckBox)
        val wrapCheckBox = findViewById<CheckBox>(R.id.wrapCheckBox)
        val collapseAllCheckBox = findViewById<CheckBox>(R.id.collapseAllCheckBox)
        val showScriptCheckBox = findViewById<CheckBox>(R.id.showScriptCheckBox)
        val showStyleCheckBox = findViewById<CheckBox>(R.id.showStyleCheckBox)
        val verticalScrollView = findViewById<ViewGroup>(R.id.verticalScrollView)
        val horizontalScrollView = findViewById<ViewGroup>(R.id.horizontalScrollView)

        val onFilterChanged = {
            CoroutineScope(Dispatchers.IO).launch {
                renderAndDisplay(sourceTextView)
            }
        }

        collapseAllCheckBox.setOnCheckedChangeListener { _, isChecked ->
            val doc = currentDocument ?: return@setOnCheckedChangeListener
            if (isChecked) {
                collapsedElements.addAll(doc.getAllElements().filterNot { 
                    it.tagName().lowercase() in listOf("html", "head", "body") 
                })
            } else {
                collapsedElements.clear()
            }
            onFilterChanged()
        }

        showScriptCheckBox.setOnCheckedChangeListener { _, _ -> onFilterChanged() }
        showStyleCheckBox.setOnCheckedChangeListener { _, _ -> onFilterChanged() }

        // 必須設定 MovementMethod 才能讓 ClickableSpan 生效
        sourceTextView.movementMethod = LinkMovementMethod.getInstance()
        
        // 初始化狀態：預設不換行
        sourceTextView.setHorizontallyScrolling(true)

        wrapCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Enable Wrap: 限制最大寬度為 HorizontalScrollView 的寬度
                sourceTextView.setHorizontallyScrolling(false)
                val scrollWidth = horizontalScrollView.width
                if (scrollWidth > 0) {
                    sourceTextView.maxWidth = scrollWidth
                }
                verticalScrollView.layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
                sourceTextView.layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
                horizontalScrollView.scrollTo(0, 0)
            } else {
                // Disable Wrap: 移除最大寬度限制，允許無限延伸
                sourceTextView.setHorizontallyScrolling(true)
                sourceTextView.maxWidth = Int.MAX_VALUE
                verticalScrollView.layoutParams.width = ViewGroup.LayoutParams.WRAP_CONTENT
                sourceTextView.layoutParams.width = ViewGroup.LayoutParams.WRAP_CONTENT
            }
            verticalScrollView.requestLayout()
            sourceTextView.requestLayout()
        }

        loadButton.setOnClickListener {
            val url = urlEditText.text.toString()
            if (url.isNotBlank()) {
                val finalUrl = if (!url.startsWith("http")) "https://$url" else url
                loadSource(finalUrl, sourceTextView, ignoreSslCheckBox.isChecked)
            } else {
                Toast.makeText(this, "Please enter a URL", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadSource(url: String, textView: TextView, ignoreSsl: Boolean) {
        val clientToUse = if (ignoreSsl) unsafeClient else defaultClient
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val request = Request.Builder().url(url).build()
                val response = clientToUse.newCall(request).execute()
                val html = response.body?.string() ?: ""

                // Use Jsoup to parse
                val doc = Jsoup.parse(html)
                doc.outputSettings().indentAmount(4).prettyPrint(true)
                
                currentDocument = doc
                collapsedElements.clear()
                
                val collapseAllCheckBox = findViewById<CheckBox>(R.id.collapseAllCheckBox)

                withContext(Dispatchers.Main) {
                    if (collapseAllCheckBox.isChecked) {
                        collapsedElements.addAll(doc.getAllElements().filterNot { 
                            it.tagName().lowercase() in listOf("html", "head", "body") 
                        })
                    }
                }

                renderAndDisplay(textView)
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    textView.text = "Failed to load: ${e.message}\n\nHint: If it's an SSL issue, try checking 'Ignore SSL'."
                }
            }
        }
    }

    private suspend fun renderAndDisplay(textView: TextView) {
        val doc = currentDocument ?: return
        
        val showScript = withContext(Dispatchers.Main) { findViewById<CheckBox>(R.id.showScriptCheckBox).isChecked }
        val showStyle = withContext(Dispatchers.Main) { findViewById<CheckBox>(R.id.showStyleCheckBox).isChecked }

        // 在 IO 線程進行複雜的渲染計算
        val builder = SpannableStringBuilder()
        renderNode(doc, builder, 0, showScript, showStyle)

        withContext(Dispatchers.Main) {
            textView.text = builder
        }
    }

    private fun renderNode(node: Node, builder: SpannableStringBuilder, indent: Int, showScript: Boolean, showStyle: Boolean) {
        val tagColor = ContextCompat.getColor(this, R.color.code_tag)
        val attrColor = ContextCompat.getColor(this, R.color.code_attribute)
        val valueColor = ContextCompat.getColor(this, R.color.code_value)
        val commentColor = ContextCompat.getColor(this, R.color.code_comment)
        val bracketColor = ContextCompat.getColor(this, R.color.code_bracket)

        val indentStr = " ".repeat(indent)

        when (node) {
            is Document -> {
                for (child in node.childNodes()) {
                    renderNode(child, builder, 0, showScript, showStyle)
                }
            }
            is Element -> {
                val tagName = node.tagName().lowercase()
                if (!showScript && tagName == "script") return
                if (!showStyle && tagName == "style") return

                val isCollapsed = collapsedElements.contains(node)
                
                // 1. Opening Tag
                builder.append(indentStr)
                val tagStart = builder.length
                builder.append("<").setSpan(ForegroundColorSpan(bracketColor), builder.length - 1, builder.length, 0)
                
                val nameStart = builder.length
                builder.append(node.tagName()).setSpan(ForegroundColorSpan(tagColor), nameStart, builder.length, 0)
                
                // Attributes
                for (attr in node.attributes()) {
                    builder.append(" ")
                    val attrStart = builder.length
                    builder.append(attr.key).setSpan(ForegroundColorSpan(attrColor), attrStart, builder.length, 0)
                    builder.append("=")
                    val valStart = builder.length
                    builder.append("\"${attr.value}\"").setSpan(ForegroundColorSpan(valueColor), valStart, builder.length, 0)
                }
                
                builder.append(">").setSpan(ForegroundColorSpan(bracketColor), builder.length - 1, builder.length, 0)
                val tagEnd = builder.length
                
                // 為標籤加上點選事件（摺疊/展開）
                builder.setSpan(object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        if (collapsedElements.contains(node)) {
                            collapsedElements.remove(node)
                        } else {
                            collapsedElements.add(node)
                        }
                        // 重新渲染
                        CoroutineScope(Dispatchers.IO).launch {
                            renderAndDisplay(widget as TextView)
                        }
                    }
                    override fun updateDrawState(ds: android.text.TextPaint) {
                        ds.isUnderlineText = false // 移除底線
                    }
                }, tagStart, tagEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

                if (isCollapsed) {
                    // 顯示摺疊符號
                    val foldStart = builder.length
                    builder.append("...")
                    builder.setSpan(ForegroundColorSpan(commentColor), foldStart, builder.length, 0)
                    
                    // 結尾標籤
                    builder.append("</").setSpan(ForegroundColorSpan(bracketColor), builder.length - 2, builder.length, 0)
                    builder.append(node.tagName()).setSpan(ForegroundColorSpan(tagColor), builder.length - node.tagName().length, builder.length, 0)
                    builder.append(">").setSpan(ForegroundColorSpan(bracketColor), builder.length - 1, builder.length, 0)
                    builder.append("\n")
                } else {
                    builder.append("\n")
                    // 2. Children
                    for (child in node.childNodes()) {
                        renderNode(child, builder, indent + 4, showScript, showStyle)
                    }
                    // 3. Closing Tag
                    builder.append(indentStr)
                    builder.append("</").setSpan(ForegroundColorSpan(bracketColor), builder.length - 2, builder.length, 0)
                    builder.append(node.tagName()).setSpan(ForegroundColorSpan(tagColor), builder.length - node.tagName().length, builder.length, 0)
                    builder.append(">").setSpan(ForegroundColorSpan(bracketColor), builder.length - 1, builder.length, 0)
                    builder.append("\n")
                }
            }
            is TextNode -> {
                val text = node.getWholeText().trim()
                if (text.isNotEmpty()) {
                    text.split("\n").forEach { line ->
                        if (line.isNotBlank()) {
                            builder.append(indentStr).append(line.trim()).append("\n")
                        }
                    }
                }
            }
            is DataNode -> {
                val data = node.getWholeData().trim()
                if (data.isNotEmpty()) {
                    // 對於 Script 或 Style 的內容，逐行處理縮排
                    data.split("\n").forEach { line ->
                        if (line.isNotBlank()) {
                            builder.append(indentStr).append(line).append("\n")
                        }
                    }
                }
            }
            is Comment -> {
                val start = builder.length
                builder.append(indentStr).append("<!--").append(node.getData()).append("-->\n")
                builder.setSpan(ForegroundColorSpan(commentColor), start, builder.length, 0)
            }
        }
    }

    private fun createUnsafeOkHttpClient(): OkHttpClient {
        try {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, SecureRandom())
            
            return OkHttpClient.Builder()
                .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .build()
        } catch (e: Exception) {
            throw RuntimeException(e)
        }
    }
}
