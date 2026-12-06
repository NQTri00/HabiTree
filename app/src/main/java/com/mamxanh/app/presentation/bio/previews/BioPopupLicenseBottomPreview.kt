package com.mamxanh.app.presentation.bio.previews
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.presentation.bio.BioReferenceSurface

@Preview(name="popup-license-bottom",widthDp=375,heightDp=812,device="spec:width=375dp,height=812dp,dpi=160")
@Composable fun BioPopupLicenseBottomPreview(){BioReferenceSurface("data",modal="license",id="",sheetBottom=true)}

