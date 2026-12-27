package app.absentmotion.physics

import am.model.Keyframe
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Stub for Cannon-es physics integration into ReGlow.
 * Future implementation will bind each Bone to a Cannon body,
 * apply stiffness/damping/spring settings, and handle inertia.
 */
class CannonWorld {
    val bones: List<CannonBody> = mutableListOf()
}
