package app.absentmotion.editor

import app.absentmotion.media.boneProperty
import app.absentmotion.model.Keyframe
import app.absentmotion.model.Layer
import app.absentmotion.model.PropRef
import app.absentmotion.model.finiteFloat
import app.absentmotion.model.formatFloats
import app.absentmotion.model.floats
import app.absentmotion.model.keyframes
import app.absentmotion.model.valueAt
import app.absentmotion.model.withKeyframes
import kotlin.math.roundToInt

internal data class BoneDynamicsSettings(
    val stiffness: Float = 80f,
    val damping: Float = 8f,
    val delayMs: Int = 80,
    val hairStrands: Int = 8,
    val hairLength: Float = 1.0f,
    val hairSpring: Float = 15f,
    val hairDamping: Float = 3f,
    val eyeStiffness: Float = 20f,
    val eyeDamping: Float = 1f,
    val eyeRange: Float = 1.0f,
    val eyeTrack: Float = 0f,
    val fingerStiffness: Float = 25f,
    val fingerDamping: Float = 2f,
    val fingerSpread: Float = 0.5f,
    val facialStiffness: Float = 30f,
    val facialDamping: Float = 1.5f,
    val facialSpread: Float = 0.8f,
    val metallic: Float = 0f,
    val roughness: Float = 1f
)

internal fun Layer.liveBoneDynamicsSettings(): BoneDynamicsSettings? {
    if ((propText("model.dynamics")?.trim()?.finiteFloat() ?: 0f) <= 0.5f) return null
    val stiffness = (propText("model.dynamics.stiffness")?.trim()?.finiteFloat() ?: 80f).coerceIn(5f, 300f)
    val damping = (propText("model.dynamics.damping")?.trim()?.finiteFloat() ?: 8f).coerceIn(1f, 40f)
    val delayMs = (propText("model.dynamics.delay")?.trim()?.finiteFloat() ?: 80f).roundToInt().coerceIn(0, 500)
    val hairStrands = (propText("model.dynamics.hairStrands")?.trim()?.finiteFloat() ?: 8f).roundToInt().coerceIn(0, 32)
    val hairLength = (propText("model.dynamics.hairLength")?.trim()?.finiteFloat() ?: 1f).coerceIn(0.1f, 5f)
    val hairSpring = (propText("model.dynamics.hairSpring")?.trim()?.finiteFloat() ?: 15f).coerceIn(1f, 50f)
    val hairDamping = (propText("model.dynamics.hairDamping")?.trim()?.finiteFloat() ?: 3f).coerceIn(0.1f, 20f)
    val eyeStiffness = (propText("model.dynamics.eyeStiffness")?.trim()?.finiteFloat() ?: 20f).coerceIn(5f, 100f)
    val eyeDamping = (propText("model.dynamics.eyeDamping")?.trim()?.finiteFloat() ?: 1f).coerceIn(0.1f, 20f)
    val eyeRange = (propText("model.dynamics.eyeRange")?.trim()?.finiteFloat() ?: 1.0f).coerceIn(0.1f, 10f)
    val eyeTrack = (propText("model.dynamics.eyeTrack")?.trim()?.finiteFloat() ?: 0f).coerceIn(0f, 360f)
    val fingerStiffness = (propText("model.dynamics.fingerStiffness")?.trim()?.finiteFloat() ?: 25f).coerceIn(5f, 100f)
    val fingerDamping = (propText("model.dynamics.fingerDamping")?.trim()?.finiteFloat() ?: 2f).coerceIn(0.1f, 20f)
    val fingerSpread = (propText("model.dynamics.fingerSpread")?.trim()?.finiteFloat() ?: 0.5f).coerceIn(0f, 5f)
    val facialStiffness = (propText("model.dynamics.facialStiffness")?.trim()?.finiteFloat() ?: 30f).coerceIn(5f, 100f)
    val facialDamping = (propText("model.dynamics.facialDamping")?.trim()?.finiteFloat() ?: 1.5f).coerceIn(0.1f, 20f)
    val facialSpread = (propText("model.dynamics.facialSpread")?.trim()?.finiteFloat() ?: 0.8f).coerceIn(0f, 5f)
    val metallic = (propText("model.dynamics.metallic")?.trim()?.finiteFloat() ?: 0f).coerceIn(0f, 1f)
    val roughness = (propText("model.dynamics.roughness")?.trim()?.finiteFloat() ?: 1f).coerceIn(0.05f, 1f)
    return BoneDynamicsSettings(stiffness, damping, delayMs, hairStrands, hairLength, hairSpring, hairDamping, eyeStiffness, eyeDamping, eyeRange, eyeTrack, fingerStiffness, fingerDamping, fingerSpread, facialStiffness, facialDamping, facialSpread, metallic, roughness)
}

internal fun Layer.withLiveBoneDynamics(settings: BoneDynamicsSettings): Layer =
    withProp("model.dynamics", "float", "1")
        .withProp("model.dynamics.stiffness", "float", settings.stiffness.coerceIn(5f, 300f).toString())
        .withProp("model.dynamics.damping", "float", settings.damping.coerceIn(1f, 40f).toString())
        .withProp("model.dynamics.delay", "float", settings.delayMs.coerceIn(0, 500).toString())
        .withProp("model.dynamics.hairStrands", "float", settings.hairStrands.coerceIn(0, 32).toString())
        .withProp("model.dynamics.hairLength", "float", settings.hairLength.coerceIn(0.1f, 5f).toString())
        .withProp("model.dynamics.hairSpring", "float", settings.hairSpring.coerceIn(1f, 50f).toString())
        .withProp("model.dynamics.hairDamping", "float", settings.hairDamping.coerceIn(0.1f, 20f).toString())
        .withProp("model.dynamics.eyeStiffness", "float", settings.eyeStiffness.coerceIn(5f, 100f).toString())
        .withProp("model.dynamics.eyeDamping", "float", settings.eyeDamping.coerceIn(0.1f, 20f).toString())
        .withProp("model.dynamics.eyeRange", "float", settings.eyeRange.coerceIn(0.1f, 10f).toString())
        .withProp("model.dynamics.eyeTrack", "float", settings.eyeTrack.coerceIn(0f, 360f).toString())
        .withProp("model.dynamics.fingerStiffness", "float", settings.fingerStiffness.coerceIn(5f, 100f).toString())
        .withProp("model.dynamics.fingerDamping", "float", settings.fingerDamping.coerceIn(0.1f, 20f).toString())
        .withProp("model.dynamics.fingerSpread", "float", settings.fingerSpread.coerceIn(0f, 5f).toString())
        .withProp("model.dynamics.facialStiffness", "float", settings.facialStiffness.coerceIn(5f, 100f).toString())
        .withProp("model.dynamics.facialDamping", "float", settings.facialDamping.coerceIn(0.1f, 20f).toString())
        .withProp("model.dynamics.facialSpread", "float", settings.facialSpread.coerceIn(0f, 5f).toString())
        .withProp("model.dynamics.metallic", "float", settings.metallic.coerceIn(0f, 1f).toString())
        .withProp("model.dynamics.roughness", "float", settings.roughness.coerceIn(0.05f, 1f).toString())

internal fun Layer.withoutLiveBoneDynamics(): Layer = withProp("model.dynamics", "float", "0")

internal fun Layer.withBoneDynamics(ref: PropRef, settings: BoneDynamicsSettings): Layer? {
    val element = element(ref) ?: return null
    val keys = element.keyframes
    if (keys.size < 2) return null
    val length = endTime - startTime
    if (length <= 0) return null
    val seconds = length / 1000f
    if (seconds <= 0f) return null
    val steps = (seconds / 0.033f).roundToInt().coerceIn(2, 4000)
    val step = seconds / steps
    val parts = if (step <= 0.034f) 1 else kotlin.math.ceil(step / 0.033f).toInt()
    val small = step / parts
    val delay = settings.delayMs.coerceIn(0, 500) / 1000f
    val stiffness = settings.stiffness.coerceIn(5f, 300f)
    val damping = settings.damping.coerceIn(1f, 40f)
    var value: Float? = null
    var velocity = 0f
    val output = ArrayList<Keyframe>(steps + 1)
    for (index in 0..steps) {
        val time = index * step
        val t = (time / seconds).coerceIn(0f, 1f)
        val before = ((time - delay).coerceAtLeast(0f) / seconds).coerceIn(0f, 1f)
        val sample = if (index == steps) 1f else before
        val text = element.valueAt(sample) ?: element["value"] ?: return null
        val target = floats(text, floatArrayOf(0f))[0]
        val current = value
        if (current == null) {
            value = target
            output.add(Keyframe(t, formatFloats(floatArrayOf(target))))
            continue
        }
        var moved: Float = current
        repeat(parts) {
            velocity += (stiffness * (target - moved) - damping * velocity) * small
            moved += velocity * small
        }
        val next = if (index == steps) target else moved
        value = next
        output.add(Keyframe(t, formatFloats(floatArrayOf(next))))
    }
    return withElement(ref, element.withKeyframes(output))
}

internal fun Layer.boneBakeRefs(node: Int, active: PropRef): List<PropRef> {
    if (keyframes(active).size >= 2) return listOf(active)
    return (0..2).map { PropRef.shape(boneProperty(node, it)) }.filter { keyframes(it).size >= 2 }
}
