package com.example.dz2

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import coil.compose.SubcomposeAsyncImage


@Composable
fun CoilImageScreen(mainViewModel: MainViewModel = viewModel()) {
    val catImageUrls by mainViewModel.catImageUrls.collectAsState()
    val loading by mainViewModel.loading.collectAsState()
    val error by mainViewModel.error.collectAsState()

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.padding(
            top = dimensionResource(R.dimen.lazy_column_padding),
            bottom = dimensionResource(R.dimen.lazy_column_padding)),
        content = {
            itemsIndexed(catImageUrls) { index, catImageUrl ->
                SubcomposeAsyncImage(
                    model = catImageUrl,
                    contentDescription = context.getString(R.string.image_description),
                    loading = {
                        Box(
                            modifier = Modifier.
                            size(dimensionResource(R.dimen.image_loading_size)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Text(text = context.getString(R.string.download_failed))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.images_padding))
                        .clickable {
                            Toast.makeText(context,
                                "${context.getString(R.string.toast_text)} ${index + 1}",
                                Toast.LENGTH_SHORT).show()
                        }
                )
            }
            item {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(dimensionResource(R.dimen.first_loading_padding))
                                .size(dimensionResource(R.dimen.image_loading_size))
                        )
                    } else if (error) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = context.getString(R.string.download_failed))
                            Button(
                                onClick = {
                                    mainViewModel.resetState()
                                    mainViewModel.loadMoreCatImages()
                                          },
                                modifier = Modifier.
                                padding(dimensionResource(R.dimen.error_button_padding))
                            ) {
                                Text(text = context.getString(R.string.try_again))
                            }
                        }
                    }
                }
            }
        }
    )

    LaunchedEffect(Unit) {
        snapshotFlow { catImageUrls.size }
            .collect { size ->
                if (size > 0 && size % 5 == 0) {
                    mainViewModel.loadMoreCatImages()
                }
            }
    }
}

@Preview(showBackground = true)
@Composable
fun CoilImageScreenPreview() {
    CoilImageScreen()
}
