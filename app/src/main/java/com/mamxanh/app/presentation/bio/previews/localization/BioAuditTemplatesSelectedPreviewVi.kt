package com.mamxanh.app.presentation.bio.previews.localization
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.presentation.bio.BioReferenceSurface

@Preview(locale="vi",name="audit-templates-selected",widthDp=375,heightDp=812,fontScale=1f,device="spec:width=375dp,height=812dp,dpi=160")
@Composable fun BioAuditTemplatesSelectedPreviewVi(){BioReferenceSurface("templates",referenceFields=mapOf("template:study25" to "true","template:water" to "true"))}
