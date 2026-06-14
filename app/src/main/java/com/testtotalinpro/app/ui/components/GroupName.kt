package com.testtotalinpro.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.testtotalinpro.app.data.NamaGroup

@Composable
fun GroupName(
    node: NamaGroup,
    level: Int = 0
) {
    var expanded by remember {
        mutableStateOf(true)
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (node.children.isNotEmpty()) {
                        expanded = !expanded
                    }
                }
                .padding(
                    start = (level * 20).dp,
                    top = 6.dp,
                    bottom = 6.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (node.children.isNotEmpty()) {
                Icon(
                    imageVector =
                        if (expanded)
                            Icons.Default.KeyboardArrowDown
                        else
                            Icons.Default.KeyboardArrowRight,
                    contentDescription = null
                )
            } else {
                Spacer(modifier = Modifier.width(24.dp))
            }

            Icon(
                imageVector =
                    if (node.children.isNotEmpty())
                        Icons.Default.Folder
                    else
                        Icons.Default.Description,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = node.group,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        if (expanded) {
            node.children.forEach { child ->
                Row(
                    modifier = Modifier.padding(
                        start = ((level + 1) * 30).dp,
                        top = 4.dp,
                        bottom = 4.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = child.nama,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
