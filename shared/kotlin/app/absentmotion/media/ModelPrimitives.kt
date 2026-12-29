package app.absentmotion.media

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

fun cubeMesh(size: Float = 1f, subdivisions: Int = 0): Mesh {
    val s = size / 2f
    val p = floatArrayOf(
        -s,-s,-s,  s,-s,-s,  s, s,-s, -s, s,-s,
        -s,-s, s,  s,-s, s,  s, s, s, -s, s, s,
    )
    val n = floatArrayOf(
        0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f,
        0f,0f,1f,  0f,0f,1f,  0f,0f,1f,  0f,0f,1f,
        -1f,0f,0f, -1f,0f,0f, -1f,0f,0f, -1f,0f,0f,
        1f,0f,0f,  1f,0f,0f,  1f,0f,0f,  1f,0f,0f,
        0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f,
        0f,1f,0f,  0f,1f,0f,  0f,1f,0f,  0f,1f,0f,
    )
    val u = floatArrayOf(
        0f,0f, 1f,0f, 1f,1f, 0f,1f,
        1f,0f, 0f,0f, 0f,1f, 1f,1f,
        0f,0f, 1f,0f, 1f,1f, 0f,1f,
        1f,0f, 0f,0f, 0f,1f, 1f,1f,
        0f,0f, 1f,0f, 1f,1f, 0f,1f,
        1f,0f, 0f,0f, 0f,1f, 1f,1f,
    )
    val t = intArrayOf(
        0,1,2, 0,2,3,
        4,5,6, 4,6,7,
        8,9,10, 8,10,11,
        12,13,14, 12,14,15,
        16,17,18, 16,18,19,
        20,21,22, 20,22,23,
    )
    val mesh = Mesh(p, n, u, IntArray(24) { 0xFFFFFFFF.toInt() }, t, IntArray(6) { -1 }, emptyList(), false, IntArray(6) { -1 }, emptyList(), null)
    return if (subdivisions > 0) subdivide(mesh, subdivisions) else mesh
}

fun sphereMesh(radius: Float = 0.5f, segments: Int = 16, rings: Int = 8): Mesh {
    val positions = mutableListOf<Float>()
    val normals = mutableListOf<Float>()
    val uvs = mutableListOf<Float>()
    val triangles = mutableListOf<Int>()
    for (r in 0..rings) {
        val phi = PI * r / rings
        for (s in 0..segments) {
            val theta = 2.0 * PI * s / segments
            val x = (sin(phi) * cos(theta)).toFloat() * radius
            val y = (cos(phi)).toFloat() * radius
            val z = (sin(phi) * sin(theta)).toFloat() * radius
            positions += listOf(x, y, z)
            val len = sqrt(x*x + y*y + z*z)
            normals += listOf(x/len, y/len, z/len)
            uvs += listOf(s.toFloat() / segments, r.toFloat() / rings)
        }
    }
    for (r in 0 until rings) {
        for (s in 0 until segments) {
            val a = r * (segments + 1) + s
            val b = a + segments + 1
            triangles += listOf(a, b, a + 1, a + 1, b, b + 1)
        }
    }
    val vertexCount = positions.size / 3
    return Mesh(positions.toFloatArray(), normals.toFloatArray(), uvs.toFloatArray(), IntArray(vertexCount) { 0xFFFFFFFF.toInt() }, triangles.toIntArray(), IntArray((positions.size / 3) / 4) { -1 }, emptyList(), false, IntArray(triangles.size / 3) { -1 }, emptyList(), null)
}

fun cylinderMesh(radius: Float = 0.5f, height: Float = 1f, segments: Int = 16): Mesh {
    val positions = mutableListOf<Float>()
    val normals = mutableListOf<Float>()
    val uvs = mutableListOf<Float>()
    val triangles = mutableListOf<Int>()
    val h = height / 2f
    // side
    for (i in 0..segments) {
        val a = 2.0 * PI * i / segments
        val x = (cos(a)).toFloat() * radius
        val z = (sin(a)).toFloat() * radius
        positions += listOf(x, -h, z, x, h, z)
        normals += listOf(x / radius, 0f, z / radius, x / radius, 0f, z / radius)
        uvs += listOf(i.toFloat() / segments, 0f, i.toFloat() / segments, 1f)
    }
    for (i in 0 until segments) {
        val a = i * 2; val b = a + 2; val c = a + 1; val d = c + 2
        triangles += listOf(a, c, b, b, c, d)
    }
    // top & bottom caps
    val topBase = positions.size / 3
    positions += listOf(0f, h, 0f)
    normals += listOf(0f, 1f, 0f)
    uvs += listOf(0.5f, 0.5f)
    val bottomBase = positions.size / 3
    positions += listOf(0f, -h, 0f)
    normals += listOf(0f, -1f, 0f)
    uvs += listOf(0.5f, 0.5f)
    for (i in 0 until segments) {
        val a = i * 2; val b = (i + 1) % segments * 2
        triangles += listOf(topBase, a + 1, b + 1)
        triangles += listOf(bottomBase, b, a)
    }
    val vertexCount = positions.size / 3
    return Mesh(positions.toFloatArray(), normals.toFloatArray(), uvs.toFloatArray(), IntArray(vertexCount) { 0xFFFFFFFF.toInt() }, triangles.toIntArray(), IntArray(vertexCount / 4) { -1 }, emptyList(), false, IntArray(triangles.size / 3) { -1 }, emptyList(), null)
}

fun planeMesh(width: Float = 1f, height: Float = 1f, subdivisions: Int = 0): Mesh {
    val hw = width / 2f; val hh = height / 2f
    val p = floatArrayOf(-hw, 0f, -hh,  hw, 0f, -hh,  hw, 0f, hh, -hw, 0f, hh)
    val n = floatArrayOf(0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f)
    val u = floatArrayOf(0f,0f, 1f,0f, 1f,1f, 0f,1f)
    val t = intArrayOf(0,1,2, 0,2,3)
    val mesh = Mesh(p, n, u, IntArray(4) { 0xFFFFFFFF.toInt() }, t, IntArray(1) { -1 }, emptyList(), false, IntArray(2) { -1 }, emptyList(), null)
    return if (subdivisions > 0) subdivide(mesh, subdivisions) else mesh
}

fun torusMesh(majorRadius: Float = 0.5f, minorRadius: Float = 0.15f, majorSegments: Int = 16, minorSegments: Int = 8): Mesh {
    val positions = mutableListOf<Float>()
    val normals = mutableListOf<Float>()
    val uvs = mutableListOf<Float>()
    val triangles = mutableListOf<Int>()
    for (i in 0..majorSegments) {
        val u = 2.0 * PI * i / majorSegments
        for (j in 0..minorSegments) {
            val v = 2.0 * PI * j / minorSegments
            val x = ((majorRadius + minorRadius * cos(v)) * cos(u)).toFloat()
            val y = (minorRadius * sin(v)).toFloat()
            val z = ((majorRadius + minorRadius * cos(v)) * sin(u)).toFloat()
            positions += listOf(x, y, z)
            val nx = (cos(v) * cos(u)).toFloat()
            val ny = (sin(v)).toFloat()
            val nz = (cos(v) * sin(u)).toFloat()
            normals += listOf(nx, ny, nz)
            uvs += listOf(i.toFloat() / majorSegments, j.toFloat() / minorSegments)
        }
    }
    for (i in 0 until majorSegments) {
        for (j in 0 until minorSegments) {
            val a = i * (minorSegments + 1) + j
            val b = a + (minorSegments + 1)
            triangles += listOf(a, b, a + 1, a + 1, b, b + 1)
        }
    }
    val vertexCount = positions.size / 3
    return Mesh(positions.toFloatArray(), normals.toFloatArray(), uvs.toFloatArray(), IntArray(vertexCount) { 0xFFFFFFFF.toInt() }, triangles.toIntArray(), IntArray(vertexCount / 4) { -1 }, emptyList(), false, IntArray(triangles.size / 3) { -1 }, emptyList(), null)
}

fun subdivide(mesh: Mesh, level: Int): Mesh {
    var result = mesh
    repeat(level) {
        val t = result.triangles
        val p = result.positions
        val n = result.normals
        val u = result.uvs
        val newPositions = mutableListOf<Float>()
        val newNormals = mutableListOf<Float>()
        val newUvs = mutableListOf<Float>()
        val newTriangles = mutableListOf<Int>()
        val vertexMap = HashMap<Long, Int>()
        fun getVertex(a: Int, b: Int): Int {
            val key = (a.toLong() shl 32) or b.toLong()
            val k = minOf(a, b).toLong() * 1_000_000 + maxOf(a, b)
            return vertexMap.getOrPut(k) {
                val i = newPositions.size / 3
                newPositions += listOf((p[a*3] + p[b*3])/2, (p[a*3+1] + p[b*3+1])/2, (p[a*3+2] + p[b*3+2])/2)
                newNormals += listOf((n[a*3] + n[b*3])/2, (n[a*3+1] + n[b*3+1])/2, (n[a*3+2] + n[b*3+2])/2)
                newUvs += listOf((u[a*2] + u[b*2])/2, (u[a*2+1] + u[b*2+1])/2)
                i
            }
        }
        for (k in 0 until t.size / 3) {
            val a = t[k*3]; val b = t[k*3+1]; val c = t[k*3+2]
            val ab = getVertex(a, b); val bc = getVertex(b, c); val ca = getVertex(c, a)
            newTriangles += listOf(a, ab, ca, ab, b, bc, ca, bc, c, ab, bc, ca)
        }
        val vertexCount = newPositions.size / 3
        result = Mesh(newPositions.toFloatArray(), newNormals.toFloatArray(), newUvs.toFloatArray(), IntArray(vertexCount) { 0xFFFFFFFF.toInt() }, newTriangles.toIntArray(), IntArray(vertexCount / 4) { -1 }, emptyList(), false, IntArray(newTriangles.size / 3) { -1 }, emptyList(), null)
    }
    return result
}

fun Mesh.triangleCount(): Int = triangles.size / 3
fun Mesh.vertexCount(): Int = positions.size / 3
