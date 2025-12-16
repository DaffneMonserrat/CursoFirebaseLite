package com.example.cursofirebaselite.presentation.login

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.cursofirebaselite.ui.theme.Black
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material3.Icon
import com.example.cursofirebaselite.R
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.TextFieldDefaults
import com.example.cursofirebaselite.ui.theme.SelectedField
import com.example.cursofirebaselite.ui.theme.UnselectedField
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.ui.Alignment



@Composable

fun LoginScreen(auth: FirebaseAuth, navigateToHome: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column (modifier = Modifier
        .fillMaxSize()
        .background(Black)
        .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ){

Row(){
    Icon(painter = painterResource(id= R.drawable.ic_back_24),
        contentDescription = "",
        tint = White,
        modifier = Modifier
        .padding(vertical = 24.dp)
            .size(24.dp)
    )
    Spacer(modifier = Modifier.weight(1f))

}
        Text("Email", color = White, fontWeight = FontWeight.Bold, fontSize = 40.sp)
        TextField(value = email,
            onValueChange = {email = it},
            modifier = Modifier.fillMaxWidth(),
            colors= TextFieldDefaults.colors(
                unfocusedIndicatorColor = UnselectedField,
                focusedIndicatorColor = SelectedField
            )
        )
        Spacer(Modifier.height(48.dp))
        Text("Password", color = White, fontWeight = FontWeight.Bold, fontSize = 40.sp)
        TextField(value = password,
            onValueChange = {password = it},
            modifier = Modifier.fillMaxWidth(),
            colors= TextFieldDefaults.colors(
                unfocusedIndicatorColor = UnselectedField,
                focusedIndicatorColor = SelectedField
            )
        )
        Spacer(Modifier.height(48.dp))
        Button(onClick = {
            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful)
                {
                   navigateToHome()
                    Log.i("aris", "Login Ok")
                }else{
                    //Error
                    Log.i("aris", "Login ko")
                }
            }
        }) {
            Text("Login")
        }
    }
}


