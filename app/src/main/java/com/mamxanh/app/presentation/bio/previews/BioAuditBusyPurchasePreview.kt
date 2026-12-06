package com.mamxanh.app.presentation.bio.previews
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.presentation.bio.BioReferenceSurface

@Preview(name="audit-busy-purchase",widthDp=375,heightDp=812,fontScale=1f,device="spec:width=375dp,height=812dp,dpi=160")
@Composable fun BioAuditBusyPurchasePreview(){BioReferenceSurface("shop",modal="purchase",id="succulent",busy=true)}
