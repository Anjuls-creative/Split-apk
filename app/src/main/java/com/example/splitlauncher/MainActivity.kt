package com.example.splitlauncher

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var apps: List<ResolveInfo>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pm = packageManager
        apps = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
        val names = apps.map { it.loadLabel(pm).toString() }
        val prefs = getSharedPreferences("p", MODE_PRIVATE)

        fun makeSpinner(key: String) = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item, names
            )
            val saved = prefs.getString(key, null)
            setSelection(apps.indexOfFirst { it.activityInfo.packageName == saved }.coerceAtLeast(0))
        }

        val top = makeSpinner("top")
        val bottom = makeSpinner("bottom")

        val button = Button(this).apply {
            text = "Buka Split Screen"
            setOnClickListener {
                val a = apps[top.selectedItemPosition].activityInfo.packageName
                val b = apps[bottom.selectedItemPosition].activityInfo.packageName
                val svc = SplitService.instance
                when {
                    a == b -> toast("Pilih 2 aplikasi yang berbeda")
                    svc == null -> {
                        toast("Aktifkan 'Split Launcher' di Aksesibilitas dulu")
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                    else -> {
                        prefs.edit().putString("top", a).putString("bottom", b).apply()
                        svc.launchSplit(a, b)
                    }
                }
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            addView(TextView(context).apply { text = "Aplikasi atas" })
            addView(top)
            addView(TextView(context).apply { text = "Aplikasi bawah" })
            addView(bottom)
            addView(button)
        }
        setContentView(root)
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
