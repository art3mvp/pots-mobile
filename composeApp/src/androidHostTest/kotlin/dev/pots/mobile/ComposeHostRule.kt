package dev.pots.mobile

import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * A Compose test rule that works in a host test of a library module. The rule shows content in a
 * plain activity that an app would declare in its manifest; a library has no such manifest, so the
 * activity is registered with Robolectric before the rule starts it.
 */
class ComposeHostRule private constructor(
    val compose: ComposeContentTestRule,
) : TestRule {
    constructor() : this(createComposeRule())

    override fun apply(
        base: Statement,
        description: Description,
    ): Statement = RuleChain.outerRule(RegisterHostActivity).around(compose).apply(base, description)

    private object RegisterHostActivity : TestRule {
        override fun apply(
            base: Statement,
            description: Description,
        ): Statement =
            object : Statement() {
                override fun evaluate() {
                    val application = RuntimeEnvironment.getApplication()
                    shadowOf(application.packageManager).addActivityIfNotPresent(
                        ComponentName(application.packageName, ComponentActivity::class.java.name),
                    )
                    base.evaluate()
                }
            }
    }
}
