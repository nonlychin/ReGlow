#pragma once

#include <cmath>
#include <vector>
#include <algorithm>

namespace am {

struct VerletParticle {
    float x, y, z;
    float px, py, pz;
    float ax, ay, az;
    float mass = 1.0f;
    bool pinned = false;

    void init(float ix, float iy, float iz) {
        x = px = ix; y = py = iy; z = pz = iz;
        ax = ay = az = 0;
    }

    void accumulate(float fx, float fy, float fz) {
        ax += fx / mass; ay += fy / mass; az += fz / mass;
    }

    void integrate(float dt) {
        if (pinned) { ax = ay = az = 0; return; }
        float vx = x - px + ax * dt * dt;
        float vy = y - py + ay * dt * dt;
        float vz = z - pz + az * dt * dt;
        px = x; py = y; pz = z;
        x += vx; y += vy; z += vz;
        ax = ay = az = 0;
    }
};

struct VerletConstraint {
    int a, b;
    float restLength;
    float stiffness = 1.0f;

    void solve(std::vector<VerletParticle>& particles) {
        VerletParticle& pa = particles[a];
        VerletParticle& pb = particles[b];
        float dx = pb.x - pa.x, dy = pb.y - pa.y, dz = pb.z - pa.z;
        float dist = std::sqrt(dx*dx + dy*dy + dz*dz);
        if (dist < 1e-6f) return;
        float diff = (dist - restLength) / dist * stiffness;
        float mx = dx * diff * 0.5f, my = dy * diff * 0.5f, mz = dz * diff * 0.5f;
        if (!pa.pinned) { pa.x += mx; pa.y += my; pa.z += mz; }
        if (!pb.pinned) { pb.x -= mx; pb.y -= my; pb.z -= mz; }
    }
};

struct VerletCloth {
    std::vector<VerletParticle> particles;
    std::vector<VerletConstraint> constraints;
    float gravity = -9.8f;
    float windX = 0, windY = 0, windZ = 0;

    void initGrid(int cols, int rows, float spacing, float startX, float startY, float startZ) {
        particles.clear();
        constraints.clear();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                VerletParticle p;
                p.init(startX + c * spacing, startY, startZ + r * spacing);
                if (r == 0) p.pinned = true;
                particles.push_back(p);
            }
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int i = r * cols + c;
                if (c < cols - 1) {
                    VerletConstraint con;
                    con.a = i; con.b = i + 1;
                    con.restLength = spacing;
                    constraints.push_back(con);
                }
                if (r < rows - 1) {
                    VerletConstraint con;
                    con.a = i; con.b = i + cols;
                    con.restLength = spacing;
                    constraints.push_back(con);
                }
            }
        }
    }

    void step(float dt, int iterations = 3) {
        for (auto& p : particles) {
            p.accumulate(0, gravity, 0);
            p.accumulate(windX, windY, windZ);
        }
        for (auto& p : particles) p.integrate(dt);
        for (int i = 0; i < iterations; i++) {
            for (auto& c : constraints) c.solve(particles);
        }
    }
};

} // namespace am
