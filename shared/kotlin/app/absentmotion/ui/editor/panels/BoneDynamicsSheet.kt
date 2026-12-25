package app.absentmotion.ui.editor.panels

import androidx.compose.foundation.background
import app.absentmotion.ui.theme.scrimClose
import app.absentmotion.ui.theme.windowFade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import app.absentmotion.R
import app.absentmotion.editor.BoneDynamicsSettings
import app.absentmotion.editor.EditorState
import app.absentmotion.editor.boneBakeRefs
import app.absentmotion.editor.liveBoneDynamicsSettings
import app.absentmotion.editor.withBoneDynamics
import app.absentmotion.editor.withLiveBoneDynamics
import app.absentmotion.editor.withoutLiveBoneDynamics
import app.absentmotion.model.Layer
import app.absentmotion.model.PropRef
import app.absentmotion.model.shownName
import app.absentmotion.platform.sheetDialogProperties
import app.absentmotion.ui.adaptive.deskLayout
import app.absentmotion.ui.editor.Action
import app.absentmotion.ui.editor.PhoneScreen
import app.absentmotion.ui.editor.SheetShape
import app.absentmotion.ui.theme.Am
import kotlin.math.abs

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 14.dp),
        color = Am.Accent,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
    )
}

@Composable
internal fun BoneDynamicsSheet(state: EditorState, layer: Layer, ref: PropRef, boneNode: Int, boneName: String, onClose: () -> Unit) {
    val stiffnessValues = listOf(40f, 80f, 120f, 160f)
    val dampingValues = listOf(4f, 8f, 12f, 20f)
    val delayValues = listOf(0, 50, 100, 200)
    val hairStrandsValues = listOf(0, 4, 8, 12, 16)
    val hairLengthValues = listOf(0.5f, 1.0f, 1.5f, 2.0f)
    val hairSpringValues = listOf(8f, 15f, 25f, 40f)
    val hairDampingValues = listOf(1f, 3f, 6f, 10f)
    val eyeStiffnessValues = listOf(10f, 20f, 40f, 80f)
    val eyeDampingValues = listOf(0.5f, 1f, 2f, 4f)
    val eyeRangeValues = listOf(0.5f, 1.0f, 2.0f, 5.0f)
    val eyeTrackValues = listOf(0f, 90f, 180f, 270f)
    val fingerStiffnessValues = listOf(10f, 20f, 40f, 80f)
    val fingerDampingValues = listOf(0.5f, 1f, 2f, 4f)
    val fingerSpreadValues = listOf(0.5f, 1.0f, 2.0f, 5.0f)
    val facialStiffnessValues = listOf(10f, 20f, 40f, 80f)
    val facialDampingValues = listOf(0.5f, 1f, 2f, 4f)
    val facialSpreadValues = listOf(0.5f, 1.0f, 2.0f, 5.0f)
    val metallicValues = listOf(0f, 0.25f, 0.5f, 0.75f, 1f)
    val roughnessValues = listOf(0.1f, 0.3f, 0.5f, 0.8f, 1f)
    val saved = layer.liveBoneDynamicsSettings()
    val bakeRefs = layer.boneBakeRefs(boneNode, ref)
    val canBake = bakeRefs.isNotEmpty()
    var stiffness by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> stiffnessValues.indices.minBy { abs(stiffnessValues[it] - s.stiffness) } } ?: 1) }
    var damping by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> dampingValues.indices.minBy { abs(dampingValues[it] - s.damping) } } ?: 1) }
    var delay by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> delayValues.indices.minBy { abs(delayValues[it] - s.delayMs) } } ?: 1) }
    var hairStrands by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> hairStrandsValues.indices.minBy { abs(hairStrandsValues[it] - s.hairStrands) } } ?: 2) }
    var hairLength by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> hairLengthValues.indices.minBy { abs(hairLengthValues[it] - s.hairLength.toDouble()).toInt() } } ?: 1) }
    var hairSpring by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> hairSpringValues.indices.minBy { abs(hairSpringValues[it] - s.hairSpring) } } ?: 1) }
    var hairDamping by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> hairDampingValues.indices.minBy { abs(hairDampingValues[it] - s.hairDamping) } } ?: 1) }
    var eyeStiffness by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> eyeStiffnessValues.indices.minBy { abs(eyeStiffnessValues[it] - s.eyeStiffness) } } ?: 1) }
    var eyeDamping by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> eyeDampingValues.indices.minBy { abs(eyeDampingValues[it] - s.eyeDamping) } } ?: 1) }
    var eyeRange by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> eyeRangeValues.indices.minBy { abs(eyeRangeValues[it] - s.eyeRange) } } ?: 1) }
    var eyeTrack by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> eyeTrackValues.indices.minBy { abs(eyeTrackValues[it] - s.eyeTrack) } } ?: 0) }
    var fingerStiffness by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> fingerStiffnessValues.indices.minBy { abs(fingerStiffnessValues[it] - s.fingerStiffness) } } ?: 1) }
    var fingerDamping by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> fingerDampingValues.indices.minBy { abs(fingerDampingValues[it] - s.fingerDamping) } } ?: 1) }
    var fingerSpread by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> fingerSpreadValues.indices.minBy { abs(fingerSpreadValues[it] - s.fingerSpread) } } ?: 0) }
    var facialStiffness by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> facialStiffnessValues.indices.minBy { abs(facialStiffnessValues[it] - s.facialStiffness) } } ?: 1) }
    var facialDamping by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> facialDampingValues.indices.minBy { abs(facialDampingValues[it] - s.facialDamping) } } ?: 1) }
    var facialSpread by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> facialSpreadValues.indices.minBy { abs(facialSpreadValues[it] - s.facialSpread) } } ?: 0) }
    var metallic by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> metallicValues.indices.minBy { abs(metallicValues[it] - s.metallic) } } ?: 0) }
    var roughness by remember(layer.id, ref) { mutableIntStateOf(saved?.let { s -> roughnessValues.indices.minBy { abs(roughnessValues[it] - s.roughness) } } ?: 4) }
    var live by remember(layer.id, ref, canBake) { mutableStateOf(saved != null || !canBake) }
    val title = stringResource(R.string.bone_dynamics)
    val stiffnessLabel = stringResource(R.string.bone_stiffness)
    val dampingLabel = stringResource(R.string.bone_damping)
    val delayLabel = stringResource(R.string.bone_delay)
    val applyLabel = stringResource(R.string.apply)
    val cancelLabel = stringResource(R.string.cancel)
    val bakeLabel = stringResource(R.string.bone_bake)
    val liveLabel = stringResource(R.string.bone_live)
    val offLabel = stringResource(R.string.audio_choice_off)
    val fade = app.absentmotion.ui.theme.rememberWindowFade(onClose)
    Dialog(fade::close, sheetDialogProperties()) {
        PhoneScreen(onDismiss = fade::close, sheet = true) {
            Box(
                Modifier.fillMaxSize().windowFade(fade).scrimClose(fade::close).systemBarsPadding(),
                if (deskLayout) Alignment.Center else Alignment.BottomCenter,
            ) {
                Column(Modifier.fillMaxWidth().clip(SheetShape).background(Am.Panel).clickable(interactionSource = null, indication = null) {}.padding(16.dp)) {
                    Text(title, color = Am.OnDark, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("${layer.shownName()} · ${boneName.ifEmpty { ref.name }}", Modifier.padding(top = 4.dp), color = Am.OnDarkDim, fontSize = 13.sp, maxLines = 1)
                    Text(stiffnessLabel, Modifier.padding(top = 12.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in stiffnessValues.indices) RampChip("${stiffnessValues[index].toInt()}", true, index == stiffness) { stiffness = index }
                    }
                    Text(dampingLabel, Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in dampingValues.indices) RampChip("${dampingValues[index].toInt()}", true, index == damping) { damping = index }
                    }
                    Text(delayLabel, Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in delayValues.indices) RampChip(if (delayValues[index] == 0) "0" else "${delayValues[index]} ms", true, index == delay) { delay = index }
                    }
                    SectionHeader(stringResource(R.string.bone_group_hair))
                    Text(stringResource(R.string.bone_hair_strands), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in hairStrandsValues.indices) RampChip("${hairStrandsValues[index]}", true, index == hairStrands) { hairStrands = index }
                    }
                    Text(stringResource(R.string.bone_hair_length), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in hairLengthValues.indices) RampChip("${hairLengthValues[index]}", true, index == hairLength) { hairLength = index }
                    }
                    Text(stringResource(R.string.bone_hair_spring), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in hairSpringValues.indices) RampChip("${hairSpringValues[index].toInt()}", true, index == hairSpring) { hairSpring = index }
                    }
                    Text(stringResource(R.string.bone_hair_damping), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in hairDampingValues.indices) RampChip("${hairDampingValues[index].toInt()}", true, index == hairDamping) { hairDamping = index }
                    }
                    SectionHeader(stringResource(R.string.bone_group_eye))
                    Text(stringResource(R.string.bone_eye_stiffness), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in eyeStiffnessValues.indices) RampChip("${eyeStiffnessValues[index].toInt()}", true, index == eyeStiffness) { eyeStiffness = index }
                    }
                    Text(stringResource(R.string.bone_eye_damping), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in eyeDampingValues.indices) RampChip("${eyeDampingValues[index]}", true, index == eyeDamping) { eyeDamping = index }
                    }
                    Text(stringResource(R.string.bone_eye_range), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in eyeRangeValues.indices) RampChip("${eyeRangeValues[index]}", true, index == eyeRange) { eyeRange = index }
                    }
                    Text(stringResource(R.string.bone_eye_track), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in eyeTrackValues.indices) RampChip("${eyeTrackValues[index].toInt()}", true, index == eyeTrack) { eyeTrack = index }
                    }
                    SectionHeader(stringResource(R.string.bone_group_finger))
                    Text(stringResource(R.string.bone_finger_stiffness), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in fingerStiffnessValues.indices) RampChip("${fingerStiffnessValues[index].toInt()}", true, index == fingerStiffness) { fingerStiffness = index }
                    }
                    Text(stringResource(R.string.bone_finger_damping), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in fingerDampingValues.indices) RampChip("${fingerDampingValues[index]}", true, index == fingerDamping) { fingerDamping = index }
                    }
                    Text(stringResource(R.string.bone_finger_spread), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in fingerSpreadValues.indices) RampChip("${fingerSpreadValues[index]}", true, index == fingerSpread) { fingerSpread = index }
                    }
                    SectionHeader(stringResource(R.string.bone_group_facial))
                    Text(stringResource(R.string.bone_facial_stiffness), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in facialStiffnessValues.indices) RampChip("${facialStiffnessValues[index].toInt()}", true, index == facialStiffness) { facialStiffness = index }
                    }
                    Text(stringResource(R.string.bone_facial_damping), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in facialDampingValues.indices) RampChip("${facialDampingValues[index]}", true, index == facialDamping) { facialDamping = index }
                    }
                    Text(stringResource(R.string.bone_facial_spread), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in facialSpreadValues.indices) RampChip("${facialSpreadValues[index]}", true, index == facialSpread) { facialSpread = index }
                    }
                    SectionHeader(stringResource(R.string.bone_group_material))
                    Text(stringResource(R.string.bone_metallic), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in metallicValues.indices) RampChip("${metallicValues[index]}", true, index == metallic) { metallic = index }
                    }
                    Text(stringResource(R.string.bone_roughness), Modifier.padding(top = 10.dp), color = Am.OnDarkDim, fontSize = 12.sp, maxLines = 1)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        for (index in roughnessValues.indices) RampChip("${roughnessValues[index]}", true, index == roughness) { roughness = index }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp).height(34.dp), Arrangement.spacedBy(6.dp)) {
                        RampChip(bakeLabel, canBake, !live) { live = false }
                        RampChip(liveLabel, true, live) { live = true }
                        RampChip(offLabel, saved != null, false) {
                            state.edit { scene -> scene.update(layer.id) { current -> current.withoutLiveBoneDynamics() } }
                            onClose()
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp), Arrangement.spacedBy(10.dp)) {
                        Action(cancelLabel, Modifier.weight(1f), onClick = onClose)
                        Action(applyLabel, Modifier.weight(1f), primary = true) {
                            val chosen = BoneDynamicsSettings(
                                stiffnessValues[stiffness], dampingValues[damping], delayValues[delay],
                                hairStrandsValues[hairStrands], hairLengthValues[hairLength],
                                hairSpringValues[hairSpring], hairDampingValues[hairDamping],
                                eyeStiffnessValues[eyeStiffness], eyeDampingValues[eyeDamping],
                                eyeRangeValues[eyeRange], eyeTrackValues[eyeTrack],
                                fingerStiffnessValues[fingerStiffness], fingerDampingValues[fingerDamping],
                                fingerSpreadValues[fingerSpread],
                                facialStiffnessValues[facialStiffness], facialDampingValues[facialDamping],
                                facialSpreadValues[facialSpread],
                                metallicValues[metallic], roughnessValues[roughness],
                            )
                            if (live) {
                                state.edit { scene -> scene.update(layer.id) { current -> current.withLiveBoneDynamics(chosen) } }
                                onClose()
                                return@Action
                            }
                            state.edit {
                                it.update(layer.id) { current ->
                                    bakeRefs.fold(current) { acc, target -> acc.withBoneDynamics(target, chosen) ?: acc }
                                }
                            }
                            onClose()
                        }
                    }
                }
            }
        }
    }
}
