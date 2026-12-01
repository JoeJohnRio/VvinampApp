package com.example.vvinamp.ui.auth
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import com.example.vvinamp.util.preview.previewSafeString
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import com.example.vvinamp.navigation.router.AuthRouter
import com.example.vvinamp.ui.theme.TSBodyMediumWhite
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.ui.widget.ButtonSolid
import com.example.vvinamp.ui.widget.TopBarCustom
import com.example.vvinamp.util.preview.PreviewTheme
import com.example.vvinamp.util.preview.navigatorDummy

@Composable
fun LoginMethodSelectionPage(
    authRouter: AuthRouter
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.onPrimary,
        topBar = { TopBarCustom(title = "", onBackClick = { authRouter.navigateBack() }) }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .background(color = MaterialTheme.colorScheme.onPrimary),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ImageTextRegister(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f),
                titleText = previewSafeString(Res.string.title_sign_up_to_start_listening, "Sign up to start listening")
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .weight(0.5f)
            ) {
                LoginSelectionButtons(
                    mainRouter = authRouter
                )
            }
        }
    }
}

@Composable
fun LoginSelectionButtons(
    mainRouter: AuthRouter
) {

    // Phone, Google and Facebook sign-in aren't built, so only email is offered.
    ButtonSolid(
        modifier = Modifier
            .padding(bottom = 48.dp),
        text = previewSafeString(Res.string.label_continue_with_email, "Continue with email"),
        imageVector = Icons.Default.Email,
        onClick = {
            mainRouter.navigateToLoginEmailPage()
        }
    )





    Text(
        modifier = Modifier
            .padding(bottom = 24.dp)
            .fillMaxWidth(),
        text = previewSafeString(Res.string.label_already_have_account, "Already have an account?"),
        style = TSDisplayMediumWhite().copy(
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.outline
        )
    )

    Text(
        modifier = Modifier
            .padding(bottom = 24.dp)
            .clickable(
                onClick = {
                    mainRouter.navigateToLoginEmailPage()
                }
            )
            .fillMaxWidth(),
        text = previewSafeString(Res.string.label_log_in, "Log in"),
        style = TSBodyMediumWhite().copy(
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
    )
}


@Preview
@Composable
private fun PagePreview() {
    PreviewTheme {
        LoginMethodSelectionPage(
            authRouter = AuthRouter(
                navigatorDummy()
            )
        )
    }
}
