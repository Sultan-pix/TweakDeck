package dev.sultan.tweakdeck

import android.view.View
import android.widget.TextView
import de.robv.android.xposed.*
import de.robv.android.xposed.callbacks.XC_LoadPackage

class Hook : IXposedHookLoadPackage {
    override fun handleLoadPackage(p: XC_LoadPackage.LoadPackageParam) {
        if (p.packageName == "dev.sultan.tweakdeck") {
            XposedHelpers.findAndHookMethod("dev.sultan.tweakdeck.Status", p.classLoader,
                "moduleActive", XC_MethodReplacement.returnConstant(true))
            return
        }
        if (p.packageName != "com.android.launcher") return
        val prefs = XSharedPreferences("dev.sultan.tweakdeck", "tweaks")
        XposedHelpers.findAndHookMethod(View::class.java, "onAttachedToWindow", object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                val v = param.thisObject as? TextView ?: return
                if (generateSequence<Class<*>>(v.javaClass) { it.superclass }
                        .none { it.simpleName == "BubbleTextView" }) return
                prefs.reload()
                val scale = prefs.getInt("scale", 100) / 100f
                v.scaleX = scale
                v.scaleY = scale
                if (prefs.getBoolean("hideLabels", false)) v.setTextColor(0)
            }
        })
    }
}
