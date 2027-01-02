package app.absentmotion.ui.editor.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.absentmotion.R
import app.absentmotion.editor.EditorState
import app.absentmotion.editor.KeyTarget
import app.absentmotion.editor.LayerPoints
import app.absentmotion.editor.liveBoneDynamicsSettings
import app.absentmotion.effects.EffectParam
import app.absentmotion.media.ModelBone
import app.absentmotion.media.boneProperty
import app.absentmotion.model.Layer
import app.absentmotion.model.PropRef
import app.absentmotion.model.Pt
import app.absentmotion.model.posed
import app.absentmotion.model.withoutPose
import app.absentmotion.ui.adaptive.deskLayout
import app.absentmotion.ui.editor.PanelIcons
import app.absentmotion.ui.editor.RecordingKeyframeButton
import app.absentmotion.ui.editor.deskVerticalScroll
import app.absentmotion.ui.home.AccentPill
import app.absentmotion.ui.theme.Am

private val TurnLabels = listOf(R.string.model_turn_x, R.string.model_turn_y, R.string.model_turn_z)

private val chosenBone = HashMap<Long, Int>()
private val chosenAxis = HashMap<Long, Int>()

internal fun jointPoints(xy: FloatArray?, bones: List<ModelBone>, chosen: Int, pick: (Int) -> Unit): LayerPoints? {
    if (xy == null || xy.size != bones.size * 2) return null
    return LayerPoints(List(bones.size) { Pt(xy[it * 2], xy[it * 2 + 1]) }, chosen, lines = bones.mapIndexedNotNull { i, b -> if (b.parent >= 0) b.parent to i else null },
        pick = pick, scene = true) { _, _ -> }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PosePanel(state: EditorState, layer: Layer, modifier: Modifier = Modifier) {
    val bones = rememberModelFacts(layer)?.bones.orEmpty()
    var chosen by remember(layer.id) { mutableIntStateOf(chosenBone[layer.id] ?: 0) }
    var axis by remember(layer.id) { mutableIntStateOf(chosenAxis[layer.id] ?: 2) }
    SideEffect {
        if (chosenBone.size > 256) chosenBone.clear()
        if (chosenAxis.size > 256) chosenAxis.clear()
        chosenBone[layer.id] = chosen
        chosenAxis[layer.id] = axis
    }
    val bone = bones.getOrNull(chosen)
    val keyRef = bone?.let { PropRef.shape(boneProperty(it.node, axis)) }
    var dynamics by remember(layer.id) { mutableStateOf(false) }
    SideEffect { state.keyTarget = bone?.let { KeyTarget(PropRef.shape(boneProperty(it.node, axis)), "0") } }
    val revision by state.engine.mediaRevision.collectAsState()
    var joints by remember { mutableStateOf<FloatArray?>(null) }
    LaunchedEffect(layer.id, layer.node, revision) {
        snapshotFlow { state.timeMs.takeUnless { state.playing } }.collectLatest { timeMs -> joints = timeMs?.let { state.engine.modelJoints(layer.id, it) } }
    }
    val points = jointPoints(joints, bones, chosen) { chosen = it }
    SideEffect { state.layerPoints = points }
    DisposableEffect(Unit) { onDispose { state.layerPoints = null } }
    Column(modifier.deskVerticalScroll().padding(horizontal = if (deskLayout) 8.dp else 6.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (deskLayout) {
            Text(stringResource(R.string.model_bones), color = Am.Caption, fontSize = 12.sp)
            val depth = remember(bones) { IntArray(bones.size).also { d -> bones.forEachIndexed { i, b -> if (b.parent in 0 until i) d[i] = d[b.parent] + 1 } } }
            val category = remember(bones) { bones.map { boneCategory(it.name) } }
            var expanded = remember { mutableStateOf(-1) }
            val groups = category.distinct()
            groups.forEachIndexed { gi, group ->
                val groupBones = bones.indices.filter { category[it] == group }
                val header = group
                Row(Modifier.fillMaxWidth().height(26.dp).padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(header, color = Am.Accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Spacer(Modifier.weight(1f))
                    Text(if (expanded.value == gi) "−" else "+", color = Am.OnDarkDim, fontSize = 12.sp)
                }
                if (expanded.value == gi) {
                    groupBones.forEach { i ->
                        val b = bones[i]
                        val on = i == chosen
                        Row(Modifier.fillMaxWidth().height(30.dp).clip(PanelShape).background(if (on) PanelDark else Am.Panel).clickable { chosen = i }
                            .padding(start = (8 + 16 * depth[i].coerceAtMost(12)).dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            PanelIcon(PanelIcons.Bone, if (on) Am.Accent else Am.Caption, size = 14.dp)
                            Text(b.name.ifEmpty { stringResource(R.string.model_bone_number, "${i + 1}") }, Modifier.padding(start = 7.dp), color = if (on) Am.Accent else Am.OnDark,
                                fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            bones.forEachIndexed { i, b ->
                val on = i == chosen
                Box(Modifier.height(28.dp).clip(CircleShape).background(if (on) Am.Field else Am.Button).then(if (on) Modifier.border(1.dp, Am.Accent, CircleShape) else Modifier)
                    .clickable { chosen = i }.padding(horizontal = 10.dp), Alignment.Center) {
                    Text(b.name.ifEmpty { stringResource(R.string.model_bone_number, "${i + 1}") }, color = if (on) Am.Accent else Am.OnDark, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
        if (bone != null) for (a in 0..2) {
            val id = boneProperty(bone.node, a)
            val param = EffectParam(id, stringResource(TurnLabels[a]), "angle", "0", -3600f, 3600f, 1f)
            EffectNumbers(state, param, layer.propText(id) ?: "0", true, axis == a, { axis = a }) { text, gesture ->
                axis = a
                state.editSelected(if (gesture) "model-$id" else null) { it.withProp(id, "float", text) }
            }
        }
        if (keyRef != null) AccentPill(stringResource(R.string.bone_dynamics), Modifier.fillMaxWidth().height(36.dp).padding(top = 4.dp),
            primary = layer.liveBoneDynamicsSettings() != null) { dynamics = true }
        val boneRefs = bone?.let { b -> (0..2).map { a -> PropRef.shape(boneProperty(b.node, a)) } } ?: emptyList()
        val keyed = boneRefs.any { layer.onKeyframe(it) }
        if (bone != null) {
            val value = layer.propText(boneProperty(bone.node, axis)) ?: "0"
            RecordingKeyframeButton(state, Modifier.fillMaxWidth().height(40.dp).padding(top = 2.dp), boneRefs.isNotEmpty(),
                { state.edit { scene -> scene.update(layer.id) { l -> (0..2).fold(l) { acc, a -> acc.withKeyframeToggled(PropRef.shape(boneProperty(bone.node, a)), value) } } } }) {
                val description = stringResource(if (keyed) R.string.a11y_remove_keyframe else R.string.a11y_add_keyframe)
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (keyed) PanelIcons.KeyframeRemove else PanelIcons.Keyframe, description, Modifier.size(20.dp), tint = Am.OnDark)
                    Text(text = description, modifier = Modifier.padding(start = 8.dp), color = Am.OnDark, fontSize = 13.sp)
                }
            }
        }
        AccentPill(stringResource(R.string.model_reset_pose), Modifier.fillMaxWidth().height(40.dp).padding(top = 4.dp), enabled = layer.posed, primary = false) {
            state.editSelected { it.withoutPose() }
        }
    }
    if (dynamics && keyRef != null) {
        val label = bone.name.ifEmpty { stringResource(R.string.model_bone_number, "${chosen + 1}") }
        BoneDynamicsSheet(state, layer, keyRef, bone.node, label) { dynamics = false }
    }
    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.model_attach), color = Am.Caption, fontSize = 12.sp)
    val attach = layer.propText("model.attach")
    val parentModels = remember(state.scene) { state.scene.layers.filter { it.kind == "model" && it.id != layer.id } }
    var selectedParent by remember(layer.id) { mutableStateOf<Long?>(null) }
    var selectedBone by remember(layer.id) { mutableStateOf<Int?>(null) }
    LaunchedEffect(attach) {
        if (attach != null && attach.contains(":")) {
            val parts = attach.split(":")
            selectedParent = parts[0].toLongOrNull()
        } else {
            selectedParent = null
            selectedBone = null
        }
    }
    val parentBones = selectedParent?.let { rememberModelFacts(state.scene.layer(it)!!)?.bones.orEmpty() } ?: emptyList()
    LaunchedEffect(parentBones, attach) {
        if (attach != null && attach.contains(":") && parentBones.isNotEmpty()) {
            val boneId = attach.split(":").getOrNull(1)?.toIntOrNull()
            if (boneId != null) {
                val idx = parentBones.indexOfFirst { it.node == boneId }
                if (idx >= 0) selectedBone = idx
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        var open1 by remember { mutableStateOf(false) }
        Box(Modifier.weight(1f).height(36.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp)).background(Am.Button).clickable { open1 = true }) {
            Text(if (selectedParent == null) stringResource(R.string.model_parent) else parentModels.find { it.id == selectedParent }?.label ?: stringResource(R.string.model_parent), Modifier.align(Alignment.Center), color = Am.OnDark, fontSize = 12.sp)
            androidx.compose.material3.DropdownMenu(expanded = open1, onDismissRequest = { open1 = false }) {
                parentModels.forEach { pl ->
                    androidx.compose.material3.DropdownMenuItem(text = { Text(pl.label.ifEmpty { "Model" }, color = Am.OnDark, fontSize = 12.sp) }, onClick = { selectedParent = pl.id; open1 = false })
                }
            }
        }
        var open2 by remember { mutableStateOf(false) }
        Box(Modifier.weight(1f).height(36.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp)).background(Am.Button).clickable { open2 = true }) {
            val parentBones = selectedParent?.let { rememberModelFacts(state.scene.layer(it)!!)?.bones.orEmpty() } ?: emptyList()
            Text(if (selectedBone == null) stringResource(R.string.model_bone) else parentBones.getOrNull(selectedBone!!)?.name ?: stringResource(R.string.model_bone), Modifier.align(Alignment.Center), color = Am.OnDark, fontSize = 12.sp)
            androidx.compose.material3.DropdownMenu(expanded = open2, onDismissRequest = { open2 = false }) {
                parentBones.forEachIndexed { i, b ->
                    androidx.compose.material3.DropdownMenuItem(text = { Text(b.name.ifEmpty { "Bone ${i+1}" }, color = Am.OnDark, fontSize = 12.sp) }, onClick = { selectedBone = i; open2 = false })
                }
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.weight(1f).height(36.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp)).background(Am.Accent).clickable {
            if (selectedParent != null && selectedBone != null) {
                val parentBones = rememberModelFacts(state.scene.layer(selectedParent!!)!!)?.bones.orEmpty()
                val boneId = parentBones.getOrNull(selectedBone!!)?.node ?: 0
                state.editSelected { it.withProp("model.attach", "string", "${selectedParent!!}:$boneId") }
            }
        }, Alignment.Center) {
            Text(stringResource(R.string.model_attach_button), color = Am.OnAccent, fontSize = 12.sp)
        }
        Box(Modifier.weight(1f).height(36.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp)).background(Am.Button).clickable {
            state.editSelected { it.withProp("model.attach", "string", "") }
            selectedParent = null
            selectedBone = null
        }, Alignment.Center) {
            Text(stringResource(R.string.model_detach), color = Am.OnDark, fontSize = 12.sp)
        }
    }
}
