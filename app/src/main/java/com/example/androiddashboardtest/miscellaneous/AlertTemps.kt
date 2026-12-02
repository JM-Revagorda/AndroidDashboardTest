package com.example.androiddashboardtest.miscellaneous

import android.app.AlertDialog
import android.content.Context

fun AlertLimit(context: Context, title: String, message: String, onDismiss: () -> Unit){
    val builder = AlertDialog.Builder(context)
    builder.setTitle(title)
    builder.setMessage(message)

    builder.setPositiveButton("OK") { dialog, which ->
        // Handle the positive button click here
        onDismiss()
    }
    builder.setNegativeButton("Cancel") { dialog, which ->
        onDismiss()
    }
    val dialog = builder.create()
    dialog.show()
}