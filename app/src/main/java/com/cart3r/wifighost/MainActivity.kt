package com.cart3r.wifighost

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var content: LinearLayout
    private lateinit var wifi: WifiManager
    private val permissionRequest = 710
    private val auditItems = listOf(
        "Router admin password changed from default",
        "WPA3-Personal enabled (or WPA2-AES if unavailable)",
        "WPS disabled if not required",
        "Router firmware is up to date",
        "Wi-Fi passphrase is long and unique",
        "Guest network separated from trusted devices",
        "Unknown connected devices reviewed in router app"
    )
    private val checkedItems = mutableSetOf<Int>()

    private val modules = listOf(
        "Network Reconnaissance", "Wi-Fi Scanning", "Network Analysis",
        "WPA2/WPA3 Security Testing", "Vulnerability Assessment",
        "Password Security Audit", "Penetration Testing", "Wireless Monitoring",
        "Linux", "Wireshark", "Nmap", "Kismet", "Aircrack-ng", "Security Reporting"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        window.statusBarColor = Color.rgb(8, 8, 8)
        window.navigationBarColor = Color.rgb(8, 8, 8)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 18)
            setBackgroundColor(Color.rgb(8, 8, 8))
        }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        addText(content, "WIFI GHOST", 30f, Color.rgb(255, 55, 75), true, Gravity.CENTER)
        addText(content, "AUTHORIZED WIFI SECURITY TOOLKIT", 12f, Color.LTGRAY, false, Gravity.CENTER)
        addText(content, "Live Android diagnostics • Local security audits • Learning lab", 12f, Color.GRAY, false, Gravity.CENTER)
        addButton(content, "RUN SECURITY OVERVIEW") { showOverview() }
        addText(content, "SECURITY MODULES", 16f, Color.rgb(255, 75, 90), true, Gravity.START)
        modules.forEach { name -> addButton(content, name) { openModule(name) } }

        output = TextView(this).apply {
            text = "Ready. Choose a module. Use only networks you own or are explicitly authorized to assess."
            textSize = 14f
            setTextColor(Color.rgb(225, 220, 220))
            setPadding(8, 20, 8, 24)
        }
        content.addView(output, matchWrap())
        setContentView(root)
    }

    private fun openModule(name: String) {
        when (name) {
            "Network Reconnaissance" -> showRecon()
            "Wi-Fi Scanning" -> requestScanPermission()
            "Network Analysis" -> showNetworkAnalysis()
            "WPA2/WPA3 Security Testing" -> showWifiSecurity()
            "Vulnerability Assessment" -> showChecklist()
            "Password Security Audit" -> showPasswordAudit()
            "Penetration Testing" -> showPentestScope()
            "Wireless Monitoring" -> showWirelessStatus()
            "Security Reporting" -> showReport()
            else -> showLearningModule(name)
        }
    }

    private fun showOverview() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        val wifiOn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        output.text = "WIFI GHOST — LIVE OVERVIEW\n\nConnection: " + if (wifiOn) "Wi-Fi" else "Not connected through Wi-Fi" +
            "\nInternet validated: " + (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true) +
            "\nMetered: " + cm.isActiveNetworkMetered +
            "\n\nChoose a module for detailed diagnostics. Android restricts some low-level wireless operations."
    }

    private fun showRecon() {
        val info = if (Build.VERSION.SDK_INT >= 31) wifi.connectionInfo else wifi.connectionInfo
        val details = StringBuilder("NETWORK RECONNAISSANCE — THIS PHONE\n\n")
        details.append("Wi-Fi enabled: ").append(wifi.isWifiEnabled).append("\n")
        details.append("SSID: ").append(cleanSsid(info.ssid)).append("\n")
        details.append("BSSID: ").append(info.bssid ?: "Unavailable").append("\n")
        details.append("Link speed: ").append(info.linkSpeed).append(" Mbps\n")
        details.append("Frequency: ").append(if (info.frequency > 0) "${info.frequency} MHz" else "Unavailable").append("\n")
        details.append("RSSI: ").append(info.rssi).append(" dBm\n")
        details.append("Local IPv4: ").append(ipv4Address()).append("\n")
        details.append("\nThis reports only the phone's current connection. It does not probe other devices.")
        output.text = details.toString()
    }

    private fun ipv4Address(): String {
        return try {
            Collections.list(NetworkInterface.getNetworkInterfaces()).flatMap { Collections.list(it.inetAddresses) }
                .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }?.hostAddress ?: "Unavailable"
        } catch (_: Exception) { "Unavailable" }
    }

    private fun requestScanPermission() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            performWifiScan()
        } else {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), permissionRequest)
            output.text = "Wi-Fi scan needs Android's location permission because the OS protects nearby Wi-Fi scan results. The app does not collect GPS location."
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionRequest && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            performWifiScan()
        } else if (requestCode == permissionRequest) {
            output.text = "Permission not granted. You can still use the other modules or enable permission in Android Settings."
        }
    }

    @Suppress("DEPRECATION")
    private fun performWifiScan() {
        if (!wifi.isWifiEnabled) {
            output.text = "Wi-Fi is turned off. Turn it on in Android Settings, then return and scan again."
            addButton(content, "OPEN WI-FI SETTINGS") { startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
            return
        }
        val started = try { wifi.startScan() } catch (_: SecurityException) { false }
        val results = try { wifi.scanResults } catch (_: SecurityException) { emptyList() }
        val sb = StringBuilder("NEARBY WI-FI SCAN\n\n")
        if (results.isEmpty()) {
            sb.append("No scan results currently available. Android may throttle scans or require Location Services to be enabled. Try again later.")
        } else {
            sb.append("Networks visible to Android: ").append(results.size).append("\n\n")
            results.sortedByDescending { it.level }.take(40).forEachIndexed { index, item ->
                sb.append(index + 1).append(". ").append(if (item.SSID.isNullOrBlank()) "(Hidden SSID)" else item.SSID)
                    .append("\n   Signal: ").append(item.level).append(" dBm")
                    .append(" • ").append(item.frequency).append(" MHz")
                    .append("\n   Security: ").append(securityLabel(item.capabilities))
                    .append("\n")
            }
        }
        sb.append("\nScan request accepted: ").append(started)
        sb.append("\nScan results are supplied by Android; this app does not attempt to connect to or attack networks.")
        output.text = sb.toString()
    }

    private fun securityLabel(caps: String): String = when {
        caps.contains("WPA3", true) || caps.contains("SAE", true) -> "WPA3 indicated"
        caps.contains("WPA2", true) -> "WPA2 indicated"
        caps.contains("WPA", true) -> "WPA indicated"
        caps.contains("WEP", true) -> "WEP (outdated; avoid)"
        caps.contains("OWE", true) -> "Enhanced Open (OWE)"
        else -> "Open / not identified"
    }

    private fun showNetworkAnalysis() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        val sb = StringBuilder("NETWORK ANALYSIS\n\n")
        sb.append("Transport: ").append(when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Mobile data"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
            else -> "Unknown / offline"
        }).append("\n")
        sb.append("Internet capability: ").append(caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true).append("\n")
        sb.append("Internet validated by Android: ").append(caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true).append("\n")
        sb.append("Metered connection: ").append(cm.isActiveNetworkMetered).append("\n")
        sb.append("Local IPv4: ").append(ipv4Address()).append("\n")
        sb.append("\nNo packet interception or device probing is performed.")
        output.text = sb.toString()
    }

    private fun showWifiSecurity() {
        val info = wifi.connectionInfo
        val sb = StringBuilder("WPA2 / WPA3 SECURITY REVIEW\n\n")
        if (Build.VERSION.SDK_INT >= 31) {
            val label = when (info.currentSecurityType) {
                WifiInfoCompat.SECURITY_TYPE_PSK -> "Personal PSK (commonly WPA2-Personal; confirm router configuration)"
                WifiInfoCompat.SECURITY_TYPE_SAE -> "WPA3-Personal (SAE)"
                WifiInfoCompat.SECURITY_TYPE_EAP -> "Enterprise EAP"
                WifiInfoCompat.SECURITY_TYPE_EAP_WPA3 -> "WPA3-Enterprise"
                WifiInfoCompat.SECURITY_TYPE_OPEN -> "Open network"
                WifiInfoCompat.SECURITY_TYPE_WEP -> "WEP — outdated"
                else -> "Unknown / Android did not expose the type"
            }
            sb.append("Android reports: ").append(label).append("\n")
        } else {
            sb.append("Android version does not expose the current security type.\n")
        }
        sb.append("Connected SSID: ").append(cleanSsid(info.ssid)).append("\n\n")
        sb.append("For a reliable audit, verify the router's Wireless/Security page directly: prefer WPA3-Personal; otherwise WPA2-AES. Avoid WEP, TKIP and open security. Disable WPS if unused.")
        output.text = sb.toString()
    }

    private fun showChecklist() {
        content.removeViews(content.indexOfChild(output) + 1, content.childCount - content.indexOfChild(output) - 1)
        output.text = "VULNERABILITY ASSESSMENT — ROUTER HARDENING\nTick each item only after checking your own router."
        auditItems.forEachIndexed { index, item ->
            val cb = CheckBox(this).apply {
                text = item
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.rgb(255, 75, 90))
                isChecked = checkedItems.contains(index)
                setOnCheckedChangeListener { _, checked -> if (checked) checkedItems.add(index) else checkedItems.remove(index) }
            }
            content.addView(cb, matchWrap())
        }
        addButton(content, "SHOW ASSESSMENT RESULT") {
            output.text = "ROUTER HARDENING RESULT\n\nCompleted: ${checkedItems.size}/${auditItems.size}\n" +
                auditItems.mapIndexed { i, s -> (if (checkedItems.contains(i)) "[x] " else "[ ] ") + s }.joinToString("\n") +
                "\n\nThis is a configuration checklist, not an exploit-based vulnerability scan."
        }
    }

    private fun showPasswordAudit() {
        output.text = "PASSWORD SECURITY AUDIT\n\nEnter a sample password or passphrase below. For privacy, use a sample—not your real Wi-Fi password. It is checked locally and never saved."
        val field = EditText(this).apply {
            hint = "Sample passphrase"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        content.addView(field, matchWrap())
        addButton(content, "AUDIT LOCALLY") {
            val value = field.text?.toString().orEmpty()
            val lengthOk = value.length >= 14
            val variety = listOf(value.any { it.isLowerCase() }, value.any { it.isUpperCase() },
                value.any { it.isDigit() }, value.any { !it.isLetterOrDigit() }).count { it }
            val common = value.lowercase() in setOf("password123", "123456789012", "qwerty123456")
            val result = when {
                value.isEmpty() -> "No sample entered."
                common -> "Weak pattern: this resembles a common password."
                value.length < 10 -> "Weak: increase length and avoid predictable words."
                lengthOk && variety >= 3 -> "Good basic indicators. A unique random passphrase is better."
                else -> "Fair: use 14+ characters, uniqueness and avoid personal details."
            }
            output.text = "PASSWORD AUDIT RESULT\n\n$result\nLength: ${value.length} characters\nCharacter groups: $variety/4\n\nThis is a simple local heuristic, not a guarantee against guessing."
            field.text?.clear()
        }
    }

    private fun showPentestScope() {
        output.text = "AUTHORIZED SECURITY TEST PLAN\n\nBefore any assessment, document:\n1. Written permission from the network owner.\n2. Exact network and devices in scope.\n3. Allowed dates and testing window.\n4. Tests explicitly allowed and prohibited.\n5. Emergency stop contact and recovery plan.\n6. Data handling and reporting rules.\n\nThis app supports planning and defensive checks; it does not launch exploits, password attacks or service-disruption tests."
    }

    private fun showWirelessStatus() {
        val info = wifi.connectionInfo
        output.text = "WIRELESS STATUS — CURRENT PHONE\n\nWi-Fi radio enabled: ${wifi.isWifiEnabled}\nSSID: ${cleanSsid(info.ssid)}\nSignal: ${info.rssi} dBm\nLink speed: ${info.linkSpeed} Mbps\nFrequency: ${info.frequency} MHz\n\nTap refresh to update. Android does not allow this app to passively capture arbitrary nearby traffic."
        addButton(content, "REFRESH WIRELESS STATUS") { showWirelessStatus() }
    }

    private fun showLearningModule(name: String) {
        val text = when (name) {
            "Linux" -> "LINUX SECURITY LEARNING\n\nLearn the terminal, files, permissions, processes and networking concepts. Safe local commands to study:\n• whoami — current account\n• uname -a — device/kernel details\n• ip addr — local interface information\n• ip route — routing table\n• ss -tuln — local listening sockets\n\nThese examples are for your own lab device."
            "Wireshark" -> "WIRESHARK — PACKET ANALYSIS\n\nWireshark is a desktop packet analyzer. Learn packet headers, DNS, TCP handshakes and TLS metadata using offline sample captures or traffic you own. Android does not provide this app with unrestricted packet capture."
            "Nmap" -> "NMAP — NETWORK DISCOVERY CONCEPTS\n\nLearn asset inventory, host discovery concepts, service identification and why written scope matters. This Android app does not run port scans or probe other devices."
            "Kismet" -> "KISMET — WIRELESS OBSERVABILITY\n\nLearn how wireless sensors observe channel activity, access-point metadata and signal trends in an authorized lab. Full monitor-mode capture generally requires supported hardware and OS privileges not available to an ordinary Android app."
            else -> "AIRCRACK-NG — WIRELESS SECURITY EDUCATION\n\nLearn Wi-Fi encryption standards, authentication design and defensive configuration. This app does not capture handshakes, crack keys or provide attack commands. Use official documentation and controlled training material."
        }
        output.text = text
    }

    private fun showReport() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        val report = "WIFI GHOST — SECURITY REPORT\n\nDate: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date())}\n" +
            "Wi-Fi connected: ${caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true}\n" +
            "Internet validated: ${caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true}\n" +
            "Metered: ${cm.isActiveNetworkMetered}\nLocal IPv4: ${ipv4Address()}\n" +
            "Router checklist: ${checkedItems.size}/${auditItems.size} completed\n\n" +
            "Recommendations: prefer WPA3 or WPA2-AES, disable unused WPS, update router firmware, change default admin credentials, use a unique passphrase and review connected devices in the router app.\n\n" +
            "Limitations: Android permissions and hardware restrict low-level scanning and packet capture. No exploit or password cracking was performed."
        output.text = report
        addButton(content, "SHARE REPORT") {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "WIFI GHOST Security Report")
                putExtra(Intent.EXTRA_TEXT, report)
            }
            startActivity(Intent.createChooser(intent, "Share security report"))
        }
    }

    private fun cleanSsid(ssid: String?): String = if (ssid.isNullOrBlank() || ssid == "<unknown ssid>") "Unavailable" else ssid.trim('"')

    private fun addText(parent: LinearLayout, text: String, size: Float, color: Int, bold: Boolean, gravity: Int) {
        parent.addView(TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color); this.gravity = gravity
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(4, 9, 4, 9)
        }, matchWrap())
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label; textSize = 13f; setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(105, 12, 28))
            setOnClickListener { action() }
        }, matchWrap())
    }

    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    private object WifiInfoCompat {
        const val SECURITY_TYPE_OPEN = 0
        const val SECURITY_TYPE_WEP = 1
        const val SECURITY_TYPE_PSK = 2
        const val SECURITY_TYPE_EAP = 3
        const val SECURITY_TYPE_SAE = 4
        const val SECURITY_TYPE_EAP_WPA3 = 5
    }
}
