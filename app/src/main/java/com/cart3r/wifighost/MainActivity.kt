package com.cart3r.wifighost

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var content: LinearLayout

    private val modules = listOf(
        "Network Reconnaissance" to "View this phone's current network connection details. No probing of other devices.",
        "Wi-Fi Scanning" to "Android-safe Wi-Fi status view. Full nearby-network scans are not performed by this starter app.",
        "Network Analysis" to "Review connection type, internet availability and metered status.",
        "WPA2/WPA3 Security Testing" to "Guided router-settings checklist for your own network. Verify WPA2-AES or WPA3 in the router's official admin app.",
        "Vulnerability Assessment" to "Defensive configuration checklist: firmware, WPS, admin password, guest network and updates.",
        "Password Security Audit" to "Check a passphrase locally for basic strength indicators. It is not transmitted or saved.",
        "Penetration Testing" to "Authorized-lab planning and scope checklist only. No exploit or password-cracking functions.",
        "Wireless Monitoring" to "Show this phone's current Wi-Fi connection state. No packet interception or traffic capture.",
        "Linux" to "Linux security-learning notes and safe lab concepts.",
        "Wireshark" to "Packet-analysis learning overview. This app does not capture or decode network traffic.",
        "Nmap" to "Network-discovery tool overview. No port scanning or host probing is built into this app.",
        "Kismet" to "Wireless-monitoring tool overview for lawful, authorized learning.",
        "Aircrack-ng" to "Wireless-security suite overview. Password cracking and attack workflows are not provided.",
        "Security Reporting" to "Generate a local summary of the checks and recommendations shown in this app."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 8, 8)
        window.navigationBarColor = Color.rgb(8, 8, 8)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(Color.rgb(8, 8, 8))
        }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        addText(content, "WIFI GHOST", 30f, Color.rgb(255, 55, 75), true, Gravity.CENTER)
        addText(content, "AUTHORIZED WIFI SECURITY TOOLKIT", 12f, Color.LTGRAY, false, Gravity.CENTER)
        addButton(content, "ONE-CLICK SECURITY CHECK") { runSafeCheck() }
        addText(content, "SECURITY MODULES", 16f, Color.rgb(255, 75, 90), true, Gravity.START)

        modules.forEach { (name, description) ->
            addButton(content, name) { showModule(name, description) }
        }

        output = TextView(this).apply {
            text = "Ready. Choose a module above.\n\nThis app is designed for defensive learning and networks you own or are authorized to assess."
            textSize = 14f
            setTextColor(Color.rgb(225, 220, 220))
            setPadding(8, 20, 8, 24)
        }
        content.addView(output, matchWrap())
        setContentView(root)
    }

    private fun showModule(name: String, description: String) {
        output.text = "$name\n${"=".repeat(name.length)}\n\n$description\n\nUse only on networks you own or have explicit permission to assess."
        if (name == "Password Security Audit") showPasswordAudit()
        if (name == "Security Reporting" || name == "Network Reconnaissance" ||
            name == "Network Analysis" || name == "Wireless Monitoring" || name == "Wi-Fi Scanning") runSafeCheck()
    }

    private fun showPasswordAudit() {
        val field = EditText(this).apply {
            hint = "Enter a sample passphrase (optional)"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(true)
            inputType = 129
        }
        content.addView(field, matchWrap())
        addButton(content, "AUDIT SAMPLE LOCALLY") {
            val value = field.text?.toString().orEmpty()
            val score = (if (value.length >= 12) 1 else 0) +
                (if (value.any { it.isLowerCase() } && value.any { it.isUpperCase() }) 1 else 0) +
                (if (value.any { it.isDigit() }) 1 else 0) +
                (if (value.any { !it.isLetterOrDigit() }) 1 else 0)
            val verdict = when {
                value.isEmpty() -> "No passphrase entered."
                value.length < 8 -> "Weak: use a longer, unique passphrase."
                score >= 3 && value.length >= 12 -> "Better: good basic indicators. Avoid reused or predictable phrases."
                else -> "Needs improvement: use 12+ characters and a unique phrase."
            }
            output.text = "PASSWORD SECURITY AUDIT\n\n$verdict\n\nPrivacy: this check runs locally in the app. The sample is not uploaded or saved."
        }
    }

    private fun runSafeCheck() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        val onWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val sb = StringBuilder()
        sb.append("WIFI GHOST — SECURITY REPORT\n")
        sb.append("============================\n\n")
        sb.append("Connection: ").append(if (onWifi) "Wi-Fi" else "Not currently using Wi-Fi").append("\n")
        if (caps != null) {
            sb.append("Internet capability: ").append(if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) "Available" else "Not detected").append("\n")
            sb.append("Validated internet: ").append(if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "Yes" else "Not confirmed").append("\n")
            sb.append("Metered network: ").append(if (cm.isActiveNetworkMetered) "Yes" else "No / not reported").append("\n")
        }
        sb.append("\nROUTER DEFENCE CHECKLIST\n")
        sb.append("[ ] Use WPA3, or WPA2-AES if WPA3 is unavailable.\n")
        sb.append("[ ] Disable WPS if it is not needed.\n")
        sb.append("[ ] Change the router administrator's default password.\n")
        sb.append("[ ] Install firmware updates from the router manufacturer.\n")
        sb.append("[ ] Use a long, unique Wi-Fi passphrase.\n")
        sb.append("[ ] Review connected devices in the router's official app.\n")
        sb.append("[ ] Use a guest network for visitors and IoT devices.\n\n")
        sb.append("PLATFORM LIMITS\n")
        sb.append("This starter app does not expose router encryption details, scan other devices, capture packets, scan ports, exploit vulnerabilities, or crack passwords.")
        output.text = sb.toString()
    }

    private fun addText(parent: LinearLayout, text: String, size: Float, color: Int, bold: Boolean, gravity: Int) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            this.gravity = gravity
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(4, 10, 4, 10)
        }, matchWrap())
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            textSize = 13f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(105, 12, 28))
            setOnClickListener { action() }
        }, matchWrap())
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )
}
