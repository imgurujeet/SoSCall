package com.imgurujeet.soscall.presentation.components

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.imgurujeet.soscall.presentation.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactPickerBottomSheet(
    context: Context,
    viewModel: HomeViewModel,
    onDismiss: () -> Unit
) {
    val allContacts = remember { viewModel.getDeviceContacts(context) }
    var searchQuery by rememberSaveable { mutableStateOf("") }


    // search results based on query
    val filteredContacts = allContacts.filter { c ->
        c.name.contains(searchQuery, ignoreCase = true) or c.phone.contains(searchQuery)
    }

    // Back press → dismiss sheet
    BackHandler {
        onDismiss()
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 4.dp
    ) {

        Column(
            modifier = Modifier.padding(12.dp).windowInsetsPadding(WindowInsets.systemBars)
        ) {


            //  Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth(),
                placeholder = { Text("Search...") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search, contentDescription = null,
                        modifier = Modifier.size( 24.dp),
                    )
                },
                shape = RoundedCornerShape(30.dp)
            )
            Spacer(Modifier.height(10.dp))

            Text(
                "Select Contact",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(10.dp))

            LazyColumn {
                items(filteredContacts) { c ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.assignEmergencyContact(context, c)
                                onDismiss()
                            }
                            .padding(vertical =1.dp),
                        shape = if(c == filteredContacts[0]) RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp) else RoundedCornerShape(5)
                    ) {
                        Text(
                            text = c.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = 12.dp).padding(top = 12.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Mobile ${c.phone}",
                           // style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }
    }
}