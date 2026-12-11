package com.mini.browser

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipInputStream

// Ikon digambar langsung dengan kode, jadi tidak perlu file gambar
class IconView(ctx: Context, kind0: Int) : View(ctx) {
    companion object {
        const val BACK = 0
        const val FORWARD = 1
        const val HOME = 2
        const val TABS = 3
        const val MENU = 4
        const val REFRESH = 5
        const val STOP = 6
        const val SEARCH = 7
        const val SHIELD = 8
        const val PLUS = 9
        const val ARROWUL = 10
        const val PASTE = 11
        const val WINDOW = 12
    }

    var kind: Int = kind0
        set(v) { field = v; invalidate() }
    var label: String = ""
        set(v) { field = v; invalidate() }

    private val d = ctx.resources.displayMetrics.density
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFFD0D0D0.toInt()
        strokeWidth = 2f * d
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFD0D0D0.toInt()
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFD0D0D0.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val path = Path()

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val cx = width / 2f
        val cy = height / 2f
        val s = 9f * d
        path.reset()
        when (kind) {
            BACK -> {
                path.moveTo(cx + s * 0.4f, cy - s)
                path.lineTo(cx - s * 0.5f, cy)
                path.lineTo(cx + s * 0.4f, cy + s)
                c.drawPath(path, line)
            }
            FORWARD -> {
                path.moveTo(cx - s * 0.4f, cy - s)
                path.lineTo(cx + s * 0.5f, cy)
                path.lineTo(cx - s * 0.4f, cy + s)
                c.drawPath(path, line)
            }
            HOME -> {
                path.moveTo(cx - s, cy - s * 0.05f)
                path.lineTo(cx, cy - s)
                path.lineTo(cx + s, cy - s * 0.05f)
                path.moveTo(cx - s * 0.7f, cy - s * 0.3f)
                path.lineTo(cx - s * 0.7f, cy + s * 0.9f)
                path.lineTo(cx + s * 0.7f, cy + s * 0.9f)
                path.lineTo(cx + s * 0.7f, cy - s * 0.3f)
                c.drawPath(path, line)
            }
            TABS -> {
                c.drawRoundRect(cx - s, cy - s, cx + s, cy + s, s * 0.35f, s * 0.35f, line)
                text.textSize = s * 1.1f
                c.drawText(label, cx, cy + text.textSize * 0.35f, text)
            }
            MENU -> {
                c.drawLine(cx - s, cy - s * 0.65f, cx + s, cy - s * 0.65f, line)
                c.drawLine(cx - s, cy, cx + s, cy, line)
                c.drawLine(cx - s, cy + s * 0.65f, cx + s, cy + s * 0.65f, line)
            }
            REFRESH -> {
                c.drawArc(RectF(cx - s, cy - s, cx + s, cy + s), 40f, 280f, false, line)
                val a = Math.toRadians(320.0)
                val nx = Math.cos(a).toFloat()
                val ny = Math.sin(a).toFloat()
                val ex = cx + s * nx
                val ey = cy + s * ny
                val tx = -ny
                val ty = nx
                path.moveTo(ex + tx * s * 0.6f, ey + ty * s * 0.6f)
                path.lineTo(ex + nx * s * 0.5f, ey + ny * s * 0.5f)
                path.lineTo(ex - nx * s * 0.5f, ey - ny * s * 0.5f)
                path.close()
                c.drawPath(path, fill)
            }
            STOP -> {
                c.drawLine(cx - s * 0.8f, cy - s * 0.8f, cx + s * 0.8f, cy + s * 0.8f, line)
                c.drawLine(cx - s * 0.8f, cy + s * 0.8f, cx + s * 0.8f, cy - s * 0.8f, line)
            }
            SEARCH -> {
                c.drawCircle(cx - s * 0.2f, cy - s * 0.2f, s * 0.7f, line)
                c.drawLine(cx + s * 0.3f, cy + s * 0.3f, cx + s * 0.95f, cy + s * 0.95f, line)
            }
            SHIELD -> {
                path.moveTo(cx, cy - s)
                path.lineTo(cx + s * 0.85f, cy - s * 0.6f)
                path.lineTo(cx + s * 0.85f, cy + s * 0.1f)
                path.quadTo(cx + s * 0.85f, cy + s * 0.7f, cx, cy + s)
                path.quadTo(cx - s * 0.85f, cy + s * 0.7f, cx - s * 0.85f, cy + s * 0.1f)
                path.lineTo(cx - s * 0.85f, cy - s * 0.6f)
                path.close()
                path.moveTo(cx - s * 0.35f, cy + s * 0.05f)
                path.lineTo(cx - s * 0.05f, cy + s * 0.35f)
                path.lineTo(cx + s * 0.4f, cy - s * 0.2f)
                c.drawPath(path, line)
            }
            PLUS -> {
                c.drawLine(cx - s, cy, cx + s, cy, line)
                c.drawLine(cx, cy - s, cx, cy + s, line)
            }
            ARROWUL -> {
                c.drawLine(cx + s * 0.7f, cy + s * 0.7f, cx - s * 0.7f, cy - s * 0.7f, line)
                path.moveTo(cx + s * 0.3f, cy - s * 0.7f)
                path.lineTo(cx - s * 0.7f, cy - s * 0.7f)
                path.lineTo(cx - s * 0.7f, cy + s * 0.3f)
                c.drawPath(path, line)
            }
            PASTE -> {
                c.drawRoundRect(cx - s * 0.75f, cy - s * 0.8f, cx + s * 0.75f, cy + s, s * 0.2f, s * 0.2f, line)
                c.drawRoundRect(cx - s * 0.35f, cy - s * 1.05f, cx + s * 0.35f, cy - s * 0.55f, s * 0.15f, s * 0.15f, line)
            }
            WINDOW -> {
                c.drawRoundRect(cx - s, cy - s * 0.8f, cx + s, cy + s * 0.8f, s * 0.25f, s * 0.25f, line)
                c.drawLine(cx - s, cy - s * 0.25f, cx + s, cy - s * 0.25f, line)
            }
        }
    }
}

class MainActivity : Activity() {

    private class Tab(val web: WebView) {
        var title = ""
        var url = ""
        var home = true
        var loading = false
        var progress = 0
        var icon: Bitmap? = null
        val handlers = ArrayList<ScriptHandler>()
    }

    private class UA(val name: String, val ua: String, val desktop: Boolean)

    private val cr = "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0"
    private val uaList = listOf(
        UA("Chrome Android - Pixel 9", "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) $cr Mobile Safari/537.36", false),
        UA("Chrome Android - Galaxy S25", "Mozilla/5.0 (Linux; Android 15; SM-S938B) $cr Mobile Safari/537.36", false),
        UA("Chrome Windows 11", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) $cr Safari/537.36", true),
        UA("Chrome macOS", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) $cr Safari/537.36", true),
        UA("Chrome Linux", "Mozilla/5.0 (X11; Linux x86_64) $cr Safari/537.36", true),
        UA("Chrome OS", "Mozilla/5.0 (X11; CrOS x86_64 14541.0.0) $cr Safari/537.36", true),
        UA("Edge Windows", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) $cr Safari/537.36 Edg/143.0.0.0", true),
        UA("Edge Android", "Mozilla/5.0 (Linux; Android 15; Pixel 9) $cr Mobile Safari/537.36 EdgA/143.0.0.0", false),
        UA("Firefox Windows", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:145.0) Gecko/20100101 Firefox/145.0", true),
        UA("Firefox Linux", "Mozilla/5.0 (X11; Linux x86_64; rv:145.0) Gecko/20100101 Firefox/145.0", true),
        UA("Firefox Android", "Mozilla/5.0 (Android 15; Mobile; rv:145.0) Gecko/145.0 Firefox/145.0", false),
        UA("Safari iPhone", "Mozilla/5.0 (iPhone; CPU iPhone OS 18_6 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.6 Mobile/15E148 Safari/604.1", false),
        UA("Safari iPad", "Mozilla/5.0 (iPad; CPU OS 18_6 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.6 Mobile/15E148 Safari/604.1", true),
        UA("Safari macOS", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.6 Safari/605.1.15", true),
        UA("Opera Windows", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) $cr Safari/537.36 OPR/125.0.0.0", true),
        UA("Samsung Internet", "Mozilla/5.0 (Linux; Android 15; SAMSUNG SM-S938B) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/28.0 Chrome/130.0.0.0 Mobile Safari/537.36", false)
    )

    private val engines = listOf(
        "Google" to "https://www.google.com/search?q=",
        "DuckDuckGo" to "https://duckduckgo.com/?q=",
        "Bing" to "https://www.bing.com/search?q="
    )

    private val adDomains = listOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com", "googletagservices.com",
        "google-analytics.com", "adservice.google.com", "2mdn.net", "adnxs.com", "taboola.com",
        "outbrain.com", "criteo.com", "criteo.net", "pubmatic.com", "rubiconproject.com", "openx.net",
        "advertising.com", "moatads.com", "scorecardresearch.com", "amazon-adsystem.com", "mgid.com",
        "popads.net", "popcash.net", "propellerads.com", "adsterra.com", "exoclick.com", "juicyads.com",
        "trafficjunky.net", "onclickads.net", "admob.com", "applovin.com", "adcolony.com", "ironsrc.com",
        "inmobi.com", "smaato.net", "mopub.com", "chartboost.com", "vungle.com", "revcontent.com",
        "zedo.com", "adform.net", "adroll.com", "yieldmo.com", "teads.tv", "smartadserver.com",
        "casalemedia.com", "bidswitch.net", "adsrvr.org", "quantserve.com", "media.net"
    )

    // Pembungkus kecil agar skrip ekstensi/userscript punya objek chrome dan GM_* dasar
    private val extShim =
        "var chrome={runtime:{id:'ext',getURL:function(p){return p},sendMessage:function(){},onMessage:{addListener:function(){}}},storage:{local:{get:function(k,cb){if(cb)cb({})},set:function(o,cb){if(cb)cb()}}}};chrome.storage.sync=chrome.storage.local;" +
        "var GM_addStyle=function(c){var s=document.createElement('style');s.textContent=c;document.head.appendChild(s);return s};" +
        "var GM_getValue=function(k,d){try{var v=localStorage.getItem('gm_'+k);return v===null?d:JSON.parse(v)}catch(e){return d}};" +
        "var GM_setValue=function(k,v){try{localStorage.setItem('gm_'+k,JSON.stringify(v))}catch(e){}};" +
        "var GM_log=function(){console.log.apply(console,arguments)};var unsafeWindow=window;"

    private val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    private lateinit var prefs: SharedPreferences
    private lateinit var root: FrameLayout
    private lateinit var main: LinearLayout
    private lateinit var content: FrameLayout
    private lateinit var homeView: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private lateinit var sugBox: LinearLayout
    private lateinit var editActions: LinearLayout
    private lateinit var leftIcon: IconView
    private lateinit var refreshIcon: IconView
    private lateinit var tabBtn: IconView
    private lateinit var titleView: TextView
    private lateinit var edit: EditText
    private lateinit var bar: ProgressBar

    private val tabs = ArrayList<Tab>()
    private val exts = ArrayList<JSONObject>()
    private var curIdx = 0
    private var customView: View? = null
    private var customCb: WebChromeClient.CustomViewCallback? = null
    private var fileCb: ValueCallback<Array<Uri>>? = null

    private val imm: InputMethodManager
        get() = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
    private fun cur(): Tab = tabs[curIdx]
    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()
    private fun hostOf(u: String): String = Uri.parse(u).host ?: u
    private fun findTab(v: WebView?): Tab? = tabs.firstOrNull { it.web === v }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("mini", Context.MODE_PRIVATE)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        if (Build.VERSION.SDK_INT >= 23) {
            if (Build.VERSION.SDK_INT <= 28 &&
                checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
            }
        }

        root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)
        main = LinearLayout(this)
        main.orientation = LinearLayout.VERTICAL
        root.addView(main, FrameLayout.LayoutParams(MATCH, MATCH))

        buildTopBar()
        buildSug()

        bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        bar.max = 100
        bar.progressTintList = ColorStateList.valueOf(0xFF4C8DFF.toInt())
        bar.visibility = View.GONE
        main.addView(bar, LinearLayout.LayoutParams(MATCH, dp(3)))

        content = FrameLayout(this)
        main.addView(content, LinearLayout.LayoutParams(MATCH, 0, 1f))

        buildBottomBar()
        buildHome()
        setContentView(root)

        loadExts()
        CookieManager.getInstance().setAcceptCookie(true)
        newTab(intent?.dataString ?: "")
    }

    // ---------- UI ----------

    private fun buildTopBar() {
        val top = LinearLayout(this)
        top.orientation = LinearLayout.HORIZONTAL
        top.gravity = Gravity.CENTER_VERTICAL

        leftIcon = IconView(this, IconView.SEARCH)
        leftIcon.setOnClickListener { startEdit() }
        top.addView(leftIcon, LinearLayout.LayoutParams(dp(52), dp(52)))

        val mid = FrameLayout(this)
        titleView = TextView(this)
        titleView.setTextColor(0xFFE6E6E6.toInt())
        titleView.textSize = 18f
        titleView.maxLines = 1
        titleView.ellipsize = TextUtils.TruncateAt.END
        titleView.gravity = Gravity.CENTER_VERTICAL
        titleView.setOnClickListener { startEdit() }
        mid.addView(titleView, FrameLayout.LayoutParams(MATCH, MATCH))

        edit = EditText(this)
        edit.setTextColor(Color.WHITE)
        edit.setHintTextColor(0xFF888888.toInt())
        edit.hint = "Cari atau ketik alamat"
        edit.textSize = 16f
        edit.isSingleLine = true
        edit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        edit.imeOptions = EditorInfo.IME_ACTION_GO
        edit.background = null
        edit.visibility = View.GONE
        edit.setOnEditorActionListener { _, _, _ ->
            val s = edit.text.toString()
            endEdit()
            loadInput(s)
            true
        }
        edit.setOnFocusChangeListener { _, has -> if (!has) endEdit() }
        edit.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (edit.visibility == View.VISIBLE) refreshSuggestions(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        mid.addView(edit, FrameLayout.LayoutParams(MATCH, MATCH))
        top.addView(mid, LinearLayout.LayoutParams(0, dp(52), 1f))

        editActions = LinearLayout(this)
        editActions.orientation = LinearLayout.HORIZONTAL
        editActions.visibility = View.GONE
        val clear = IconView(this, IconView.STOP)
        clear.setOnClickListener { edit.setText("") }
        val paste = IconView(this, IconView.PASTE)
        paste.setOnClickListener { pasteIntoEdit() }
        val go = IconView(this, IconView.FORWARD)
        go.setOnClickListener {
            val s = edit.text.toString()
            endEdit()
            loadInput(s)
        }
        editActions.addView(clear, LinearLayout.LayoutParams(dp(40), dp(52)))
        editActions.addView(paste, LinearLayout.LayoutParams(dp(40), dp(52)))
        editActions.addView(go, LinearLayout.LayoutParams(dp(40), dp(52)))
        top.addView(editActions, LinearLayout.LayoutParams(WRAP, dp(52)))

        refreshIcon = IconView(this, IconView.REFRESH)
        refreshIcon.setOnClickListener {
            val t = cur()
            if (t.loading) {
                t.web.stopLoading()
                t.loading = false
                updateUi()
            } else {
                applyUA(t.web)
                t.web.reload()
            }
        }
        top.addView(refreshIcon, LinearLayout.LayoutParams(dp(52), dp(52)))

        main.addView(top, LinearLayout.LayoutParams(MATCH, dp(52)))
    }

    private fun buildSug() {
        sugBox = LinearLayout(this)
        sugBox.orientation = LinearLayout.VERTICAL
        val bg = GradientDrawable()
        bg.setColor(Color.BLACK)
        val r = dp(20).toFloat()
        bg.setCornerRadii(floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r))
        sugBox.background = bg
        sugBox.visibility = View.GONE
        main.addView(sugBox, LinearLayout.LayoutParams(MATCH, WRAP))
    }

    private fun buildBottomBar() {
        bottomBar = LinearLayout(this)
        bottomBar.orientation = LinearLayout.HORIZONTAL
        fun add(v: IconView, click: () -> Unit) {
            v.setOnClickListener { click() }
            bottomBar.addView(v, LinearLayout.LayoutParams(0, MATCH, 1f))
        }
        add(IconView(this, IconView.BACK)) { goBackNav(false) }
        add(IconView(this, IconView.FORWARD)) { goForward() }
        add(IconView(this, IconView.HOME)) { goHome() }
        tabBtn = IconView(this, IconView.TABS)
        add(tabBtn) { showTabs() }
        add(IconView(this, IconView.MENU)) { showMenu() }
        main.addView(bottomBar, LinearLayout.LayoutParams(MATCH, dp(56)))
    }

    private fun buildHome() {
        homeView = LinearLayout(this)
        homeView.orientation = LinearLayout.VERTICAL
        homeView.gravity = Gravity.CENTER
        homeView.setBackgroundColor(Color.BLACK)
        homeView.setPadding(dp(24), 0, dp(24), dp(60))

        val logo = ImageView(this)
        logo.setImageResource(R.mipmap.ic_launcher)
        homeView.addView(logo, LinearLayout.LayoutParams(dp(96), dp(96)))

        val name = TextView(this)
        name.text = "Mini Browser"
        name.setTextColor(0xFFE6E6E6.toInt())
        name.textSize = 20f
        name.typeface = Typeface.DEFAULT_BOLD
        name.gravity = Gravity.CENTER
        homeView.addView(name, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dp(12) })

        val pill = TextView(this)
        pill.text = "Cari atau ketik alamat"
        pill.setTextColor(0xFF9E9E9E.toInt())
        pill.textSize = 15f
        pill.gravity = Gravity.CENTER_VERTICAL
        pill.setPadding(dp(20), 0, dp(20), 0)
        val bg = GradientDrawable()
        bg.setColor(0xFF121212.toInt())
        bg.setStroke(dp(1), 0xFF3A3A3A.toInt())
        bg.cornerRadius = dp(28).toFloat()
        pill.background = bg
        pill.setOnClickListener { startEdit() }
        homeView.addView(pill, LinearLayout.LayoutParams(MATCH, dp(52)).apply { topMargin = dp(28) })
    }

    private fun updateUi() {
        val t = cur()
        val editing = edit.visibility == View.VISIBLE
        leftIcon.kind = if (editing) IconView.SEARCH else if (t.home) IconView.SEARCH else IconView.SHIELD
        titleView.text = if (t.home) "Beranda" else if (t.title.isNotEmpty()) t.title else hostOf(t.url)
        refreshIcon.visibility = if (editing) View.GONE else if (t.home) View.INVISIBLE else View.VISIBLE
        refreshIcon.kind = if (t.loading) IconView.STOP else IconView.REFRESH
        bar.visibility = if (t.loading && !t.home) View.VISIBLE else View.GONE
        bar.progress = t.progress
        tabBtn.label = tabs.size.toString()
    }

    private fun showCurrent() {
        endEdit()
        content.removeAllViews()
        val t = cur()
        if (t.home) {
            content.addView(homeView, FrameLayout.LayoutParams(MATCH, MATCH))
        } else {
            content.addView(t.web, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        updateUi()
    }

    // ---------- Mode ketik alamat ----------

    private fun startEdit() {
        titleView.visibility = View.GONE
        edit.visibility = View.VISIBLE
        editActions.visibility = View.VISIBLE
        refreshIcon.visibility = View.GONE
        bottomBar.visibility = View.GONE
        sugBox.visibility = View.VISIBLE
        leftIcon.kind = IconView.SEARCH
        edit.setText(if (cur().home) "" else cur().url)
        edit.requestFocus()
        edit.selectAll()
        refreshSuggestions(edit.text.toString())
        edit.post { imm.showSoftInput(edit, InputMethodManager.SHOW_IMPLICIT) }
    }

    private fun endEdit() {
        if (edit.visibility != View.VISIBLE) return
        edit.visibility = View.GONE
        editActions.visibility = View.GONE
        sugBox.visibility = View.GONE
        bottomBar.visibility = View.VISIBLE
        titleView.visibility = View.VISIBLE
        edit.clearFocus()
        imm.hideSoftInputFromWindow(edit.windowToken, 0)
        updateUi()
    }

    private fun pasteIntoEdit() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val txt = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() ?: ""
        if (txt.isNotEmpty()) {
            edit.setText(txt)
            edit.setSelection(edit.text.length)
        } else {
            toast("Clipboard kosong")
        }
    }

    private fun refreshSuggestions(q0: String) {
        sugBox.removeAllViews()
        val q = q0.trim()
        val t = cur()
        if (q.isEmpty() || (!t.home && q == t.url)) {
            if (!t.home) {
                val title = if (t.title.isNotEmpty()) t.title else hostOf(t.url)
                sugBox.addView(sugRow(IconView.WINDOW, title, t.url, t.url) { endEdit() })
            }
            return
        }
        sugBox.addView(sugRow(IconView.SEARCH, q, "Cari dengan " + engines[engineIdx()].first, null) {
            endEdit()
            loadInput(q)
        })
        var n = 0
        for (b in loadBookmarks()) {
            if (n >= 3) break
            if (b.first.contains(q, true) || b.second.contains(q, true)) {
                sugBox.addView(sugRow(IconView.WINDOW, b.first, b.second, b.second) {
                    endEdit()
                    loadInput(b.second)
                })
                n++
            }
        }
    }

    private fun sugRow(icon: Int, title: String, sub: String?, fill: String?, onClick: () -> Unit): View {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(dp(6), dp(4), dp(2), dp(4))
        row.addView(IconView(this, icon), LinearLayout.LayoutParams(dp(44), dp(44)))
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        val t1 = TextView(this)
        t1.text = title
        t1.maxLines = 1
        t1.ellipsize = TextUtils.TruncateAt.END
        t1.textSize = 16f
        t1.setTextColor(Color.WHITE)
        col.addView(t1)
        if (sub != null) {
            val t2 = TextView(this)
            t2.text = sub
            t2.maxLines = 1
            t2.ellipsize = TextUtils.TruncateAt.END
            t2.textSize = 13f
            t2.setTextColor(0xFF9E9E9E.toInt())
            col.addView(t2)
        }
        row.addView(col, LinearLayout.LayoutParams(0, WRAP, 1f))
        if (fill != null) {
            val a = IconView(this, IconView.ARROWUL)
            a.setOnClickListener {
                edit.setText(fill)
                edit.setSelection(edit.text.length)
            }
            row.addView(a, LinearLayout.LayoutParams(dp(48), dp(48)))
        }
        row.setOnClickListener { onClick() }
        return row
    }

    // ---------- Tab & navigasi ----------

    private fun newTab(url: String = "") {
        val t = Tab(createWebView())
        tabs.add(t)
        curIdx = tabs.size - 1
        registerStart(t)
        if (url.isNotEmpty()) {
            t.home = false
            t.url = url
            t.loading = true
            t.web.loadUrl(url)
        }
        showCurrent()
    }

    private fun closeTab(i: Int) {
        val t = tabs[i]
        tabs.removeAt(i)
        (t.web.parent as? ViewGroup)?.removeView(t.web)
        t.web.stopLoading()
        t.web.destroy()
        if (tabs.isEmpty()) {
            newTab()
            return
        }
        if (i < curIdx) curIdx-- else if (curIdx >= tabs.size) curIdx = tabs.size - 1
        showCurrent()
    }

    private fun goHome() {
        val t = cur()
        t.web.stopLoading()
        t.loading = false
        t.home = true
        showCurrent()
    }

    private fun goForward() {
        val t = cur()
        if (t.home) {
            val u = t.web.url
            if (!u.isNullOrEmpty()) {
                t.home = false
                t.url = u
                t.title = t.web.title ?: ""
                showCurrent()
            }
        } else if (t.web.canGoForward()) {
            t.web.goForward()
        }
    }

    private fun goBackNav(exitIfNone: Boolean) {
        if (customView != null) { hideCustom(); return }
        if (edit.visibility == View.VISIBLE) { endEdit(); return }
        val t = cur()
        if (!t.home && t.web.canGoBack()) { t.web.goBack(); return }
        if (!t.home) {
            if (tabs.size > 1) closeTab(curIdx) else goHome()
            return
        }
        if (tabs.size > 1) closeTab(curIdx) else if (exitIfNone) finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        goBackNav(true)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val d = intent?.dataString
        if (d != null) newTab(d)
    }

    private fun loadInput(input: String) {
        if (input.trim().isEmpty()) return
        val url = resolve(input)
        val t = cur()
        t.home = false
        t.url = url
        t.title = ""
        t.loading = true
        t.progress = 5
        showCurrent()
        t.web.loadUrl(url)
    }

    private fun engineIdx(): Int = prefs.getInt("engine", 0).coerceIn(0, engines.size - 1)

    private fun resolve(input: String): String {
        val q = input.trim()
        val low = q.lowercase()
        if (low.startsWith("http://") || low.startsWith("https://") || low.startsWith("file://") ||
            low.startsWith("about:") || low.startsWith("data:")) return q
        val hostLike = !q.contains(" ") && (q.contains(".") || low.startsWith("localhost"))
        if (hostLike) {
            val local = Regex("^(\\d{1,3}\\.){3}\\d{1,3}(:\\d+)?(/.*)?$").matches(q) || low.startsWith("localhost")
            return (if (local) "http://" else "https://") + q
        }
        return engines[engineIdx()].second + Uri.encode(q)
    }

    // ---------- WebView ----------

    private fun applyUA(w: WebView) {
        var ua = prefs.getString("ua_str", "") ?: ""
        var desktop = prefs.getBoolean("ua_desktop", false)
        if (prefs.getString("ua_mode", "") == "file") {
            val lines = (prefs.getString("ua_file", "") ?: "").split("\n").filter { it.isNotBlank() }
            if (lines.isNotEmpty()) {
                ua = lines.random()
                desktop = !ua.contains("Mobile")
            }
        }
        w.settings.userAgentString = ua
        w.settings.useWideViewPort = true
        w.settings.loadWithOverviewMode = desktop
    }

    private fun createWebView(): WebView {
        val w = WebView(this)
        val s = w.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.builtInZoomControls = true
        s.displayZoomControls = false
        s.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        s.allowFileAccess = false
        applyUA(w)
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true)

        w.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val req = request ?: return false
                val uri = req.url
                val u = uri.toString()
                val sc = uri.scheme ?: ""
                if (sc == "http" || sc == "https" || sc == "about" || sc == "data" ||
                    sc == "blob" || sc == "javascript" || sc == "file") return false
                try {
                    val i = if (u.startsWith("intent:")) Intent.parseUri(u, Intent.URI_INTENT_SCHEME)
                    else Intent(Intent.ACTION_VIEW, Uri.parse(u))
                    i.addCategory(Intent.CATEGORY_BROWSABLE)
                    i.component = null
                    i.selector = null
                    startActivity(i)
                } catch (e: Exception) {
                }
                return true
            }

            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                if (adOn() && request != null) {
                    val h = request.url.host ?: ""
                    if (isAd(h)) {
                        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                val t = findTab(view) ?: return
                t.loading = true
                t.progress = 5
                t.icon = null
                if (url != null) t.url = url
                if (t === cur()) updateUi()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val t = findTab(view) ?: return
                t.loading = false
                t.progress = 100
                if (url != null) t.url = url
                t.title = view?.title ?: ""
                if (t === cur()) updateUi()
                if (view != null && url != null) injectExts(view, url)
            }
        }

        w.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                val t = findTab(view) ?: return
                t.progress = newProgress
                if (t === cur()) updateUi()
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                val t = findTab(view) ?: return
                t.title = title ?: ""
                if (t === cur()) updateUi()
            }

            override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
                val t = findTab(view) ?: return
                t.icon = icon
            }

            override fun onShowCustomView(view: View?, callback: WebChromeClient.CustomViewCallback?) {
                if (view == null || customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customCb = callback
                view.setBackgroundColor(Color.BLACK)
                root.addView(view, FrameLayout.LayoutParams(MATCH, MATCH))
                main.visibility = View.GONE
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            }

            override fun onHideCustomView() {
                hideCustom()
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: WebChromeClient.FileChooserParams?
            ): Boolean {
                fileCb?.onReceiveValue(null)
                fileCb = filePathCallback
                return try {
                    startActivityForResult(fileChooserParams!!.createIntent(), 100)
                    true
                } catch (e: Exception) {
                    fileCb = null
                    false
                }
            }
        }

        w.setDownloadListener { url, ua, cd, mime, _ -> download(url, ua, cd, mime) }

        w.setOnLongClickListener {
            val r = w.hitTestResult
            val link = r.extra
            if ((r.type == WebView.HitTestResult.SRC_ANCHOR_TYPE ||
                    r.type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE) && link != null) {
                AlertDialog.Builder(this)
                    .setTitle(link)
                    .setItems(arrayOf("Buka di tab baru", "Salin tautan")) { _, i ->
                        if (i == 0) newTab(link) else copy(link)
                    }
                    .show()
                true
            } else {
                false
            }
        }
        return w
    }

    private fun hideCustom() {
        val v = customView ?: return
        root.removeView(v)
        customView = null
        main.visibility = View.VISIBLE
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        customCb?.onCustomViewHidden()
        customCb = null
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 100) {
            fileCb?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
            fileCb = null
        } else if (requestCode == 101) {
            val uri = data?.data
            if (resultCode == RESULT_OK && uri != null) readUAFile(uri)
        } else if (requestCode == 102) {
            val uri = data?.data
            if (resultCode == RESULT_OK && uri != null) {
                installExt(uri)
                showExts()
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun download(url: String, ua: String?, cd: String?, mime: String?) {
        try {
            val r = DownloadManager.Request(Uri.parse(url))
            r.setMimeType(mime)
            if (ua != null) r.addRequestHeader("User-Agent", ua)
            val ck = CookieManager.getInstance().getCookie(url)
            if (ck != null) r.addRequestHeader("Cookie", ck)
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, cd, mime))
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(r)
            toast("Mengunduh...")
        } catch (e: Exception) {
            toast("Gagal mengunduh")
        }
    }

    // ---------- Panel dari bawah (tab & menu) ----------

    private fun newSheet(): Pair<Dialog, LinearLayout> {
        val dlg = Dialog(this)
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        val bg = GradientDrawable()
        bg.setColor(0xFF111111.toInt())
        val r = dp(20).toFloat()
        bg.setCornerRadii(floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f))
        box.background = bg
        box.setPadding(0, dp(8), 0, dp(4))
        dlg.setContentView(box)
        dlg.setCanceledOnTouchOutside(true)
        val w = dlg.window
        if (w != null) {
            w.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            w.setLayout(MATCH, WRAP)
            val lp = w.attributes
            lp.gravity = Gravity.BOTTOM
            lp.y = dp(56)
            lp.windowAnimations = android.R.style.Animation_InputMethod
            w.attributes = lp
        }
        return Pair(dlg, box)
    }

    private fun addScroll(box: LinearLayout, list: LinearLayout, contentPx: Int) {
        val sc = ScrollView(this)
        sc.addView(list)
        val maxH = (resources.displayMetrics.heightPixels * 0.55f).toInt()
        box.addView(sc, LinearLayout.LayoutParams(MATCH, minOf(contentPx, maxH)))
    }

    private fun tabIcon(t: Tab): View {
        val ic = t.icon
        if (ic != null) {
            val iv = ImageView(this)
            iv.setImageBitmap(ic)
            return iv
        }
        val tv = TextView(this)
        tv.text = if (t.home) "B" else hostOf(t.url).replace("www.", "").take(1).uppercase()
        tv.gravity = Gravity.CENTER
        tv.textSize = 14f
        tv.setTextColor(Color.WHITE)
        val g = GradientDrawable()
        g.shape = GradientDrawable.OVAL
        g.setColor(0xFF3A3A3A.toInt())
        tv.background = g
        return tv
    }

    private fun showTabs() {
        val (dlg, box) = newSheet()
        val list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL
        for (i in tabs.indices) {
            val t = tabs[i]
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(dp(16), 0, dp(8), 0)
            row.addView(tabIcon(t), LinearLayout.LayoutParams(dp(28), dp(28)))
            val tv = TextView(this)
            tv.text = if (t.home) "Beranda" else if (t.title.isNotEmpty()) t.title else hostOf(t.url)
            tv.maxLines = 1
            tv.ellipsize = TextUtils.TruncateAt.END
            tv.textSize = 16f
            tv.gravity = Gravity.CENTER_VERTICAL
            tv.setPadding(dp(14), 0, dp(8), 0)
            tv.setTextColor(if (i == curIdx) 0xFF8AB4F8.toInt() else Color.WHITE)
            row.addView(tv, LinearLayout.LayoutParams(0, MATCH, 1f))
            row.setOnClickListener {
                curIdx = i
                showCurrent()
                dlg.dismiss()
            }
            val x = IconView(this, IconView.STOP)
            x.setOnClickListener {
                dlg.dismiss()
                closeTab(i)
                showTabs()
            }
            row.addView(x, LinearLayout.LayoutParams(dp(44), dp(44)))
            list.addView(row, LinearLayout.LayoutParams(MATCH, dp(52)))
        }
        addScroll(box, list, tabs.size * dp(52))
        val plus = IconView(this, IconView.PLUS)
        plus.setOnClickListener {
            dlg.dismiss()
            newTab()
        }
        box.addView(plus, LinearLayout.LayoutParams(MATCH, dp(52)))
        dlg.show()
    }

    private fun showMenu() {
        val (dlg, box) = newSheet()
        val list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL
        var count = 0
        fun item(label: String, value: String, act: () -> Unit) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(dp(20), 0, dp(20), 0)
            val l = TextView(this)
            l.text = label
            l.textSize = 16f
            l.setTextColor(Color.WHITE)
            l.gravity = Gravity.CENTER_VERTICAL
            row.addView(l, LinearLayout.LayoutParams(0, MATCH, 1f))
            if (value.isNotEmpty()) {
                val v = TextView(this)
                v.text = value
                v.textSize = 13f
                v.maxLines = 1
                v.maxWidth = dp(170)
                v.ellipsize = TextUtils.TruncateAt.END
                v.gravity = Gravity.CENTER_VERTICAL
                v.setTextColor(0xFF8AB4F8.toInt())
                row.addView(v, LinearLayout.LayoutParams(WRAP, MATCH))
            }
            row.setOnClickListener {
                dlg.dismiss()
                act()
            }
            list.addView(row, LinearLayout.LayoutParams(MATCH, dp(50)))
            count++
        }
        val extOn = exts.count { it.optBoolean("enabled", true) }
        item("Tab baru", "") { newTab() }
        item("Tambah bookmark", "") { addBookmark() }
        item("Bookmark", "") { showBookmarks() }
        item("Ekstensi", "$extOn aktif") { showExts() }
        item("User agent", prefs.getString("ua_name", "Default (bawaan)") ?: "") { showUA() }
        item("Mesin pencari", engines[engineIdx()].first) { showEngine() }
        item("Ad block", if (adOn()) "ON" else "OFF") { toggleAdBlock() }
        item("Salin cookies", "") { copyCookies() }
        item("Muat cookies", "") { askLoadCookies() }
        item("Salin tautan", "") { if (cur().home) toast("Buka halaman dulu") else copy(cur().url) }
        item("Bagikan", "") { if (cur().home) toast("Buka halaman dulu") else share(cur().url) }
        item("Hapus data browsing", "") { clearData() }
        item("Keluar", "") { finish() }
        addScroll(box, list, count * dp(50))
        dlg.show()
    }

    private fun copy(text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("url", text))
        toast("Tautan disalin")
    }

    private fun share(url: String) {
        val i = Intent(Intent.ACTION_SEND)
        i.type = "text/plain"
        i.putExtra(Intent.EXTRA_TEXT, url)
        startActivity(Intent.createChooser(i, "Bagikan"))
    }

    private fun clearData() {
        CookieManager.getInstance().removeAllCookies(null)
        WebStorage.getInstance().deleteAllData()
        for (t in tabs) {
            t.web.clearCache(true)
            t.web.clearHistory()
        }
        toast("Data browsing dihapus")
    }

    // ---------- Ekstensi (content script & userscript) ----------

    private fun extDir(): File {
        val d = File(filesDir, "ext")
        if (!d.exists()) d.mkdirs()
        return d
    }

    private fun loadExts() {
        exts.clear()
        val fs = extDir().listFiles() ?: return
        for (f in fs.sortedBy { it.name }) {
            try {
                exts.add(JSONObject(f.readText()))
            } catch (e: Exception) {
            }
        }
    }

    private fun saveExt(e: JSONObject) {
        File(extDir(), e.optString("id") + ".json").writeText(e.toString())
    }

    private fun pickExtFile() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
        i.addCategory(Intent.CATEGORY_OPENABLE)
        i.type = "*/*"
        try {
            startActivityForResult(i, 102)
        } catch (e: Exception) {
            toast("Pemilih file tidak tersedia")
        }
    }

    private fun findZip(b: ByteArray): Int {
        var i = 0
        val lim = minOf(b.size - 4, 200000)
        while (i <= lim) {
            if (b[i] == 0x50.toByte() && b[i + 1] == 0x4B.toByte() &&
                b[i + 2] == 0x03.toByte() && b[i + 3] == 0x04.toByte()) return i
            i++
        }
        return -1
    }

    private fun installExt(uri: Uri) {
        try {
            val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return
            if (bytes.size > 30 * 1024 * 1024) {
                toast("File terlalu besar")
                return
            }
            val fname = (uri.lastPathSegment ?: "Ekstensi").substringAfterLast('/')
            var name = fname
            val scripts = JSONArray()
            val zs = findZip(bytes)
            if (zs >= 0) {
                // .zip atau .crx: baca manifest.json lalu ambil content_scripts
                val files = HashMap<String, ByteArray>()
                val zis = ZipInputStream(ByteArrayInputStream(bytes, zs, bytes.size - zs))
                var en = zis.nextEntry
                while (en != null) {
                    val n = en.name
                    if (!en.isDirectory && (n.endsWith(".js") || n.endsWith(".css") || n.endsWith(".json"))) {
                        files[n] = zis.readBytes()
                    }
                    zis.closeEntry()
                    en = zis.nextEntry
                }
                zis.close()
                val mp = files.keys.filter { it == "manifest.json" || it.endsWith("/manifest.json") }
                    .minByOrNull { it.length }
                if (mp == null) {
                    toast("manifest.json tidak ditemukan")
                    return
                }
                val base = mp.removeSuffix("manifest.json")
                val m = JSONObject(String(files[mp]!!, Charsets.UTF_8).trimStart('\uFEFF'))
                name = m.optString("name", fname)
                if (name.startsWith("__MSG_")) name = fname
                val cs = m.optJSONArray("content_scripts")
                if (cs != null) {
                    for (i in 0 until cs.length()) {
                        val c = cs.getJSONObject(i)
                        val js = StringBuilder()
                        val css = StringBuilder()
                        val ja = c.optJSONArray("js")
                        if (ja != null) {
                            for (k in 0 until ja.length()) {
                                val b = files[base + ja.getString(k).removePrefix("/")]
                                if (b != null) js.append(String(b, Charsets.UTF_8)).append("\n;\n")
                            }
                        }
                        val ca = c.optJSONArray("css")
                        if (ca != null) {
                            for (k in 0 until ca.length()) {
                                val b = files[base + ca.getString(k).removePrefix("/")]
                                if (b != null) css.append(String(b, Charsets.UTF_8)).append("\n")
                            }
                        }
                        val s = JSONObject()
                        s.put("matches", c.optJSONArray("matches") ?: JSONArray())
                        s.put("excludes", c.optJSONArray("exclude_matches") ?: JSONArray())
                        s.put("js", js.toString())
                        s.put("css", css.toString())
                        s.put("start", c.optString("run_at", "document_idle") == "document_start")
                        scripts.put(s)
                    }
                }
            } else {
                // .user.js / .js: baca header ==UserScript==
                val text = String(bytes, Charsets.UTF_8)
                val matches = JSONArray()
                val excludes = JSONArray()
                var startRun = false
                var inHead = false
                for (line in text.lines()) {
                    val t = line.trim()
                    if (t.contains("==UserScript==")) {
                        inHead = true
                        continue
                    }
                    if (t.contains("==/UserScript==")) break
                    if (!inHead) continue
                    val mm = Regex("^//\\s*@(\\S+)\\s+(.*)$").find(t) ?: continue
                    val key = mm.groupValues[1]
                    val v = mm.groupValues[2].trim()
                    when (key) {
                        "name" -> name = v
                        "match", "include" -> matches.put(v)
                        "exclude", "exclude-match" -> excludes.put(v)
                        "run-at" -> if (v == "document-start") startRun = true
                    }
                }
                if (matches.length() == 0) matches.put("<all_urls>")
                val s = JSONObject()
                s.put("matches", matches)
                s.put("excludes", excludes)
                s.put("js", text)
                s.put("css", "")
                s.put("start", startRun)
                scripts.put(s)
            }
            if (scripts.length() == 0) {
                toast("Tidak ada content script atau userscript di file ini")
                return
            }
            val e = JSONObject()
            e.put("id", System.currentTimeMillis().toString())
            e.put("name", name)
            e.put("enabled", true)
            e.put("scripts", scripts)
            saveExt(e)
            loadExts()
            refreshStart()
            toast("Terpasang: $name")
        } catch (ex: Exception) {
            toast("Gagal memasang: " + (ex.message ?: ""))
        }
    }

    private fun glob(g: String, s: String): Boolean {
        val sb = StringBuilder("^")
        for (ch in g) {
            if (ch == '*') sb.append(".*") else sb.append(Regex.escape(ch.toString()))
        }
        sb.append("$")
        return try {
            Regex(sb.toString(), RegexOption.IGNORE_CASE).matches(s)
        } catch (e: Exception) {
            false
        }
    }

    private fun urlMatch(p: String, url: String): Boolean {
        if (p.isEmpty()) return false
        if (p == "<all_urls>") return url.startsWith("http://") || url.startsWith("https://")
        if (p.length > 2 && p.startsWith("/") && p.endsWith("/")) {
            return try {
                Regex(p.substring(1, p.length - 1)).containsMatchIn(url)
            } catch (e: Exception) {
                false
            }
        }
        val m = Regex("^(\\*|https?|file)://([^/]*)(/.*)$").find(p)
        if (m == null) return glob(p, url)
        val scheme = m.groupValues[1]
        val host = m.groupValues[2].lowercase()
        val path = m.groupValues[3]
        val u = Uri.parse(url)
        val us = u.scheme ?: return false
        if (scheme == "*") {
            if (us != "http" && us != "https") return false
        } else if (scheme != us) {
            return false
        }
        val uh = (u.host ?: "").lowercase()
        if (host != "*") {
            if (host.startsWith("*.")) {
                val base = host.substring(2)
                if (uh != base && !uh.endsWith(".$base")) return false
            } else if (host != uh) {
                return false
            }
        }
        val up = (u.encodedPath ?: "/") + (if (u.encodedQuery != null) "?" + u.encodedQuery else "")
        return glob(path, up)
    }

    private fun matchesAny(arr: JSONArray?, url: String): Boolean {
        if (arr == null) return false
        for (i in 0 until arr.length()) {
            if (urlMatch(arr.optString(i), url)) return true
        }
        return false
    }

    // Skrip yang jalan sebelum halaman dimuat (run_at: document_start)
    private fun startSupported(): Boolean =
        WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)

    private fun registerStart(t: Tab) {
        for (h in t.handlers) {
            try {
                h.remove()
            } catch (e: Exception) {
            }
        }
        t.handlers.clear()
        if (!startSupported()) return
        for (e in exts) {
            if (!e.optBoolean("enabled", true)) continue
            val arr = e.optJSONArray("scripts") ?: continue
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                if (!s.optBoolean("start", false)) continue
                try {
                    t.handlers.add(WebViewCompat.addDocumentStartJavaScript(t.web, startJs(s), setOf("*")))
                } catch (ex: Exception) {
                }
            }
        }
    }

    private fun refreshStart() {
        for (t in tabs) registerStart(t)
        if (tabs.isNotEmpty() && !cur().home) cur().web.reload()
    }

    private fun escRe(s: String): String {
        val special = "\\^\$.|?*+()[]{}/"
        val sb = StringBuilder()
        for (ch in s) {
            if (special.indexOf(ch) >= 0) sb.append('\\')
            sb.append(ch)
        }
        return sb.toString()
    }

    private fun patternRegex(p: String): String {
        if (p.isEmpty()) return ""
        if (p == "<all_urls>") return "^https?://"
        if (p.length > 2 && p.startsWith("/") && p.endsWith("/")) return p.substring(1, p.length - 1)
        val m = Regex("^(\\*|https?|file)://([^/]*)(/.*)$").find(p)
        if (m == null) return "^" + escRe(p).replace("\\*", ".*") + "\$"
        val scheme = m.groupValues[1]
        val host = m.groupValues[2]
        val path = m.groupValues[3]
        val sb = StringBuilder("^")
        sb.append(if (scheme == "*") "https?" else escRe(scheme))
        sb.append(":\\/\\/")
        if (host == "*") {
            sb.append("[^/]*")
        } else if (host.startsWith("*.")) {
            sb.append("([^/]*\\.)?").append(escRe(host.substring(2)))
        } else {
            sb.append(escRe(host))
        }
        sb.append(escRe(path).replace("\\*", ".*"))
        sb.append("\$")
        return sb.toString()
    }

    private fun matchJs(arr: JSONArray?): String {
        if (arr == null || arr.length() == 0) return "false"
        val parts = ArrayList<String>()
        for (i in 0 until arr.length()) {
            val src = patternRegex(arr.optString(i))
            if (src.isNotEmpty()) parts.add("new RegExp(" + JSONObject.quote(src) + ",'i').test(H)")
        }
        return if (parts.isEmpty()) "false" else parts.joinToString("||")
    }

    private fun startJs(s: JSONObject): String {
        val css = s.optString("css", "")
        val js = s.optString("js", "")
        val sb = StringBuilder()
        sb.append("(function(){var H=location.href;")
        sb.append("if(!(").append(matchJs(s.optJSONArray("matches"))).append("))return;")
        sb.append("if(").append(matchJs(s.optJSONArray("excludes"))).append(")return;")
        if (css.isNotEmpty()) {
            sb.append("try{var st=document.createElement('style');st.textContent=")
                .append(JSONObject.quote(css))
                .append(";(document.head||document.documentElement).appendChild(st);}catch(e){}")
        }
        if (js.isNotEmpty()) {
            sb.append(extShim).append("try{\n").append(js).append("\n}catch(e){}")
        }
        sb.append("})();")
        return sb.toString()
    }

    private fun injectExts(w: WebView, url: String) {
        if (!url.startsWith("http")) return
        val skipStart = startSupported()
        for (e in exts) {
            if (!e.optBoolean("enabled", true)) continue
            val arr = e.optJSONArray("scripts") ?: continue
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                if (skipStart && s.optBoolean("start", false)) continue
                if (!matchesAny(s.optJSONArray("matches"), url)) continue
                if (matchesAny(s.optJSONArray("excludes"), url)) continue
                val css = s.optString("css", "")
                if (css.isNotEmpty()) {
                    w.evaluateJavascript(
                        "(function(){var s=document.createElement('style');s.textContent=" +
                            JSONObject.quote(css) +
                            ";(document.head||document.documentElement).appendChild(s);})();", null)
                }
                val js = s.optString("js", "")
                if (js.isNotEmpty()) {
                    w.evaluateJavascript(
                        "(function(){" + extShim + "try{\n" + js + "\n}catch(e){console.log(e)}})();", null)
                }
            }
        }
    }

    private fun showExts() {
        val (dlg, box) = newSheet()
        val head = TextView(this)
        head.text = "Ekstensi"
        head.textSize = 18f
        head.typeface = Typeface.DEFAULT_BOLD
        head.setTextColor(Color.WHITE)
        head.setPadding(dp(20), dp(10), dp(20), dp(6))
        box.addView(head)
        if (exts.isEmpty()) {
            val info = TextView(this)
            info.text = "Belum ada ekstensi.\nMendukung ekstensi Chrome berbasis content script (.zip / .crx) dan userscript (.user.js). Background script, popup, dan API chrome.* lengkap tidak didukung."
            info.textSize = 13f
            info.setTextColor(0xFF9E9E9E.toInt())
            info.setPadding(dp(20), dp(4), dp(20), dp(12))
            box.addView(info)
        } else {
            val list = LinearLayout(this)
            list.orientation = LinearLayout.VERTICAL
            for (e in exts) {
                val on = e.optBoolean("enabled", true)
                val row = LinearLayout(this)
                row.orientation = LinearLayout.HORIZONTAL
                row.gravity = Gravity.CENTER_VERTICAL
                row.setPadding(dp(20), 0, dp(8), 0)
                val tv = TextView(this)
                tv.text = e.optString("name", "Ekstensi") + (if (on) "  (ON)" else "  (OFF)")
                tv.maxLines = 1
                tv.ellipsize = TextUtils.TruncateAt.END
                tv.textSize = 16f
                tv.gravity = Gravity.CENTER_VERTICAL
                tv.setTextColor(if (on) 0xFF8AB4F8.toInt() else 0xFF777777.toInt())
                row.addView(tv, LinearLayout.LayoutParams(0, MATCH, 1f))
                row.setOnClickListener {
                    e.put("enabled", !on)
                    saveExt(e)
                    refreshStart()
                    dlg.dismiss()
                    showExts()
                }
                val x = IconView(this, IconView.STOP)
                x.setOnClickListener {
                    File(extDir(), e.optString("id") + ".json").delete()
                    loadExts()
                    refreshStart()
                    dlg.dismiss()
                    showExts()
                }
                row.addView(x, LinearLayout.LayoutParams(dp(44), dp(44)))
                list.addView(row, LinearLayout.LayoutParams(MATCH, dp(52)))
            }
            addScroll(box, list, exts.size * dp(52))
        }
        val add = TextView(this)
        add.text = "+ Pasang ekstensi"
        add.textSize = 16f
        add.gravity = Gravity.CENTER
        add.setTextColor(0xFF8AB4F8.toInt())
        add.setOnClickListener {
            dlg.dismiss()
            pickExtFile()
        }
        box.addView(add, LinearLayout.LayoutParams(MATCH, dp(52)))
        dlg.show()
    }

    // ---------- Ad block, UA dari file, cookies ----------

    private fun adOn(): Boolean = prefs.getBoolean("adblock", true)

    private fun isAd(h: String): Boolean {
        val host = h.lowercase()
        if (host.startsWith("ads.") || host.startsWith("adserver.")) return true
        return adDomains.any { host == it || host.endsWith(".$it") }
    }

    private fun toggleAdBlock() {
        prefs.edit().putBoolean("adblock", !adOn()).apply()
        toast("Ad block " + (if (adOn()) "ON" else "OFF"))
        if (!cur().home) cur().web.reload()
    }

    private fun pickUAFile() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
        i.addCategory(Intent.CATEGORY_OPENABLE)
        i.type = "*/*"
        try {
            startActivityForResult(i, 101)
        } catch (e: Exception) {
            toast("Pemilih file tidak tersedia")
        }
    }

    private fun readUAFile(uri: Uri) {
        try {
            val txt = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
            val lines = txt.split("\n").map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
            if (lines.isEmpty()) {
                toast("File kosong")
                return
            }
            prefs.edit().putString("ua_mode", "file")
                .putString("ua_name", "File .txt (" + lines.size + " UA)")
                .putString("ua_file", lines.joinToString("\n")).apply()
            for (t in tabs) applyUA(t.web)
            toast(lines.size.toString() + " UA dimuat, ganti tiap refresh")
        } catch (e: Exception) {
            toast("Gagal membaca file")
        }
    }

    private fun copyCookies() {
        val t = cur()
        if (t.home) {
            toast("Buka situsnya dulu")
            return
        }
        val c = CookieManager.getInstance().getCookie(t.url)
        if (c.isNullOrEmpty()) {
            toast("Tidak ada cookies")
            return
        }
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("cookies", c))
        toast("Cookies " + hostOf(t.url) + " disalin")
    }

    private fun askLoadCookies() {
        val t = cur()
        if (t.home) {
            toast("Buka situsnya dulu, lalu muat cookies")
            return
        }
        val et = EditText(this)
        et.setTextColor(Color.WHITE)
        et.hint = "nama=nilai; nama2=nilai2"
        et.minLines = 4
        et.gravity = Gravity.TOP
        AlertDialog.Builder(this)
            .setTitle("Muat cookies untuk " + hostOf(t.url))
            .setView(et)
            .setPositiveButton("Muat") { _, _ ->
                val cm = CookieManager.getInstance()
                var n = 0
                for (part in et.text.toString().split(";", "\n")) {
                    val p = part.trim()
                    if (p.contains("=")) {
                        cm.setCookie(t.url, "$p; Path=/")
                        n++
                    }
                }
                cm.flush()
                toast("$n cookies dimuat")
                t.web.reload()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ---------- Bookmark ----------

    private fun loadBookmarks(): List<Pair<String, String>> {
        val raw = prefs.getString("bm", "") ?: ""
        if (raw.isEmpty()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val p = line.split("\u0001")
            if (p.size == 2) Pair(p[0], p[1]) else null
        }
    }

    private fun saveBookmarks(l: List<Pair<String, String>>) {
        val s = l.joinToString("\n") { it.first.replace("\n", " ").replace("\u0001", " ") + "\u0001" + it.second }
        prefs.edit().putString("bm", s).apply()
    }

    private fun addBookmark() {
        val t = cur()
        if (t.home || t.url.isEmpty()) {
            toast("Buka halaman dulu")
            return
        }
        val list = loadBookmarks().toMutableList()
        if (list.any { it.second == t.url }) {
            toast("Sudah ada di bookmark")
            return
        }
        list.add(Pair(if (t.title.isNotEmpty()) t.title else hostOf(t.url), t.url))
        saveBookmarks(list)
        toast("Bookmark ditambahkan")
    }

    private fun showBookmarks() {
        val list = loadBookmarks()
        if (list.isEmpty()) {
            AlertDialog.Builder(this).setTitle("Bookmark").setMessage("Belum ada bookmark.")
                .setPositiveButton("OK", null).show()
            return
        }
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        val scroll = ScrollView(this)
        scroll.addView(box)
        val dlg = AlertDialog.Builder(this).setTitle("Bookmark").setView(scroll)
            .setNegativeButton("Tutup", null).create()
        for (b in list) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(dp(16), dp(8), dp(8), dp(8))
            val col = LinearLayout(this)
            col.orientation = LinearLayout.VERTICAL
            val t1 = TextView(this)
            t1.text = b.first
            t1.maxLines = 1
            t1.ellipsize = TextUtils.TruncateAt.END
            t1.textSize = 15f
            t1.setTextColor(Color.WHITE)
            val t2 = TextView(this)
            t2.text = b.second
            t2.maxLines = 1
            t2.ellipsize = TextUtils.TruncateAt.END
            t2.textSize = 12f
            t2.setTextColor(0xFF9E9E9E.toInt())
            col.addView(t1)
            col.addView(t2)
            col.setOnClickListener {
                loadInput(b.second)
                dlg.dismiss()
            }
            row.addView(col, LinearLayout.LayoutParams(0, WRAP, 1f))
            val del = IconView(this, IconView.STOP)
            del.setOnClickListener {
                val n = loadBookmarks().toMutableList()
                n.removeAll { it.second == b.second }
                saveBookmarks(n)
                dlg.dismiss()
                showBookmarks()
            }
            row.addView(del, LinearLayout.LayoutParams(dp(40), dp(40)))
            box.addView(row)
        }
        dlg.show()
    }

    // ---------- User agent & mesin pencari ----------

    private fun setUA(name: String, ua: String, desktop: Boolean) {
        prefs.edit().putString("ua_name", name).putString("ua_str", ua)
            .putBoolean("ua_desktop", desktop).putString("ua_mode", "").apply()
        for (t in tabs) applyUA(t.web)
        if (!cur().home) cur().web.reload()
        toast("User agent: $name")
    }

    private fun showUA() {
        val names = ArrayList<String>()
        names.add("Default (bawaan)")
        for (u in uaList) names.add(u.name)
        names.add("Acak (random)")
        names.add("Custom (ketik sendiri)")
        names.add("Dari file .txt (acak tiap refresh)")
        val now = prefs.getString("ua_name", "Default (bawaan)") ?: ""
        AlertDialog.Builder(this)
            .setTitle("User Agent")
            .setSingleChoiceItems(names.toTypedArray(), names.indexOf(now)) { d, i ->
                d.dismiss()
                when {
                    i == 0 -> setUA("Default (bawaan)", "", false)
                    i <= uaList.size -> {
                        val u = uaList[i - 1]
                        setUA(u.name, u.ua, u.desktop)
                    }
                    i == uaList.size + 1 -> {
                        val u = uaList.random()
                        setUA(u.name, u.ua, u.desktop)
                    }
                    i == uaList.size + 2 -> askCustomUA()
                    else -> pickUAFile()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun askCustomUA() {
        val et = EditText(this)
        et.setText(prefs.getString("ua_custom", ""))
        et.setTextColor(Color.WHITE)
        et.hint = "Mozilla/5.0 (...)"
        AlertDialog.Builder(this)
            .setTitle("User agent custom")
            .setView(et)
            .setPositiveButton("Simpan") { _, _ ->
                val s = et.text.toString().trim()
                prefs.edit().putString("ua_custom", s).apply()
                if (s.isEmpty()) setUA("Default (bawaan)", "", false)
                else setUA("Custom", s, !s.contains("Mobile"))
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEngine() {
        val names = engines.map { it.first }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Mesin pencari")
            .setSingleChoiceItems(names, engineIdx()) { d, i ->
                prefs.edit().putInt("engine", i).apply()
                d.dismiss()
                toast("Mesin pencari: " + names[i])
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
