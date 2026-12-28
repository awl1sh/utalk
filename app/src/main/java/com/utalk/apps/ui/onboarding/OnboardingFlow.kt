package com.utalk.apps.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.utalk.apps.data.remote.FirebaseLearningService
import kotlinx.coroutines.launch

private enum class Step { LANGUAGE, ACCOUNT, PLACEMENT }

@Composable
fun OnboardingFlow(
    firebase: FirebaseLearningService,
    onComplete: (languageCode: String, level: String) -> Unit
) {
    var step by remember { mutableStateOf(Step.LANGUAGE) }
    var language by remember { mutableStateOf("en") }
    var accountMode by remember { mutableStateOf("login") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var answer by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()

    val copy = when (language) {
        "fa" -> mapOf(
            "welcome" to "به Utalk خوش آمدید", "choose" to "زبان برنامه را انتخاب کنید",
            "continue" to "ادامه", "account" to "حساب کاربری", "login" to "ورود",
            "register" to "ساخت حساب", "email" to "ایمیل", "password" to "رمز عبور",
            "guest" to "ادامه بدون حساب", "test" to "آزمون تعیین سطح",
            "question" to "کدام جمله برای معرفی خود درست است؟",
            "option1" to "My name is Sara.", "option2" to "I name Sara is.",
            "finish" to "شروع یادگیری", "loading" to "لطفاً صبر کنید",
            "firebaseMissing" to "ورود آنلاین هنوز فعال نشده است؛ تنظیم Firebase لازم است.",
            "english" to "انگلیسی", "persian" to "فارسی", "spanish" to "اسپانیایی"
        )
        "es" -> mapOf(
            "welcome" to "Bienvenido a Utalk", "choose" to "Elige el idioma de la aplicación",
            "continue" to "Continuar", "account" to "Tu cuenta", "login" to "Iniciar sesión",
            "register" to "Crear cuenta", "email" to "Correo electrónico", "password" to "Contraseña",
            "guest" to "Continuar sin cuenta", "test" to "Prueba de nivel",
            "question" to "¿Qué frase es correcta para presentarte?",
            "option1" to "My name is Sara.", "option2" to "I name Sara is.",
            "finish" to "Empezar a aprender", "loading" to "Un momento",
            "firebaseMissing" to "El acceso en línea no está activado. Configura Firebase.",
            "english" to "Inglés", "persian" to "Persa", "spanish" to "Español"
        )
        else -> mapOf(
            "welcome" to "Welcome to Utalk", "choose" to "Choose your app language",
            "continue" to "Continue", "account" to "Your account", "login" to "Sign in",
            "register" to "Create account", "email" to "Email", "password" to "Password",
            "guest" to "Continue as guest", "test" to "Placement test",
            "question" to "Which sentence correctly introduces yourself?",
            "option1" to "My name is Sara.", "option2" to "I name Sara is.",
            "finish" to "Start learning", "loading" to "Please wait",
            "firebaseMissing" to "Online accounts are not enabled yet. Firebase setup is required.",
            "english" to "English", "persian" to "Persian", "spanish" to "Spanish"
        )
    }
    val level = if (answer == 0) "A2" else "A1"

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text("Utalk", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            when (step) {
                Step.LANGUAGE -> copy.getValue("welcome")
                Step.ACCOUNT -> copy.getValue("account")
                Step.PLACEMENT -> copy.getValue("test")
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (step) {
                    Step.LANGUAGE -> {
                        Text(copy.getValue("choose"))
                        listOf("en" to copy.getValue("english"), "fa" to copy.getValue("persian"), "es" to copy.getValue("spanish")).forEach { (code, label) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = language == code, onClick = { language = code })
                                Text(label)
                            }
                        }
                        Button(onClick = { step = Step.ACCOUNT }, modifier = Modifier.fillMaxWidth()) { Text(copy.getValue("continue")) }
                    }
                    Step.ACCOUNT -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { accountMode = "login"; error = null }) { Text(copy.getValue("login")) }
                            OutlinedButton(onClick = { accountMode = "register"; error = null }) { Text(copy.getValue("register")) }
                        }
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(copy.getValue("email")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text(copy.getValue("password")) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                        if (!firebase.isConfigured) Text(copy.getValue("firebaseMissing"), color = MaterialTheme.colorScheme.error)
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(
                            enabled = !busy && firebase.isConfigured && email.contains("@") && password.length >= 6,
                            onClick = {
                                busy = true
                                error = null
                                scope.launch {
                                    val result = if (accountMode == "register") firebase.register(email, password) else firebase.signIn(email, password)
                                    busy = false
                                    result.fold(onSuccess = { step = Step.PLACEMENT }, onFailure = { error = it.message ?: "Authentication failed" })
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (busy) copy.getValue("loading") else if (accountMode == "register") copy.getValue("register") else copy.getValue("login")) }
                        OutlinedButton(onClick = { step = Step.PLACEMENT }, modifier = Modifier.fillMaxWidth()) { Text(copy.getValue("guest")) }
                    }
                    Step.PLACEMENT -> {
                        Text(copy.getValue("question"), fontWeight = FontWeight.SemiBold)
                        listOf(copy.getValue("option1"), copy.getValue("option2")).forEachIndexed { index, option ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = answer == index, onClick = { answer = index })
                                Text(option)
                            }
                        }
                        Text(if (answer == -1) "A1" else level, color = MaterialTheme.colorScheme.primary)
                        Button(onClick = { onComplete(language, level) }, enabled = answer >= 0, modifier = Modifier.fillMaxWidth()) {
                            Text(copy.getValue("finish"))
                        }
                    }
                }
            }
        }
    }
}
