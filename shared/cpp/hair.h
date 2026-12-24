#pragma once

#include <cstddef>
#include <cstdint>
#include <vector>

namespace am {

struct HairDynamics {
    float strands = 8;
    float length = 1;
    float spring = 15;
    float damping = 3;
};

struct EyeDynamics {
    float stiffness = 20;
    float damping = 1;
    float range = 1.0f;
    float track = 0.0f;
};

struct FingerDynamics {
    float stiffness = 25;
    float damping = 2;
    float spread = 0.5f;
};

inline std::vector<int> HairChainDepths(const std::vector<int>& parents,
                                        const std::vector<std::uint8_t>& hair,
                                        const HairDynamics& dynamics) {
    std::vector<int> depths(parents.size(), 0);
    if (hair.size() != parents.size() || dynamics.strands < 1) return depths;
    const int limit = (int)(dynamics.strands + 0.5f);
    int kept = 0;
    for (std::size_t b = 0; b < parents.size(); b++) {
        if (hair[b] == 0) continue;
        const int parent = parents[b];
        if (parent < 0 || hair[parent] == 0) {
            if (kept >= limit) continue;
            kept++;
            depths[b] = 1;
        } else if (depths[parent] > 0) {
            depths[b] = depths[parent] + 1;
        }
    }
    return depths;
}

inline float HairStiffness(int depth, const HairDynamics& dynamics) {
    const float flop = 1 + (depth > 1 ? (depth - 1) * dynamics.length : 0);
    const float stiffness = dynamics.spring / flop;
    return stiffness < 1 ? 1 : stiffness;
}

inline std::vector<int> EyeChainDepths(const std::vector<int>& parents,
                                        const std::vector<std::uint8_t>& eye) {
    std::vector<int> depths(parents.size(), 0);
    if (eye.size() != parents.size()) return depths;
    for (std::size_t b = 0; b < parents.size(); b++) {
        if (eye[b] == 0) continue;
        const int parent = parents[b];
        if (parent < 0) {
            depths[b] = 1;
        } else if (depths[parent] > 0) {
            depths[b] = depths[parent] + 1;
        }
    }
    return depths;
}

inline std::vector<int> FingerChainDepths(const std::vector<int>& parents,
                                          const std::vector<std::uint8_t>& finger) {
    std::vector<int> depths(parents.size(), 0);
    if (finger.size() != parents.size()) return depths;
    for (std::size_t b = 0; b < parents.size(); b++) {
        if (finger[b] == 0) continue;
        const int parent = parents[b];
        if (parent < 0) {
            depths[b] = 1;
        } else if (depths[parent] > 0) {
            depths[b] = depths[parent] + 1;
        }
    }
    return depths;
}

inline float EyeStiffness(int depth, const EyeDynamics& dynamics) {
    const float flop = 1 + (depth > 1 ? (depth - 1) * dynamics.range : 0);
    const float stiffness = dynamics.stiffness / flop;
    return stiffness < 1 ? 1 : stiffness;
}

inline float FingerStiffness(int depth, const FingerDynamics& dynamics) {
    const float spread = 1 + (depth > 1 ? (depth - 1) * dynamics.spread : 0);
    const float stiffness = dynamics.stiffness / spread;
    return stiffness < 1 ? 1 : stiffness;
}

struct FacialDynamics {
    float stiffness = 30;
    float damping = 1.5;
    float spread = 0.8f;
};

inline std::vector<int> FacialChainDepths(const std::vector<int>& parents,
                                          const std::vector<std::uint8_t>& facial) {
    std::vector<int> depths(parents.size(), 0);
    if (facial.size() != parents.size()) return depths;
    for (std::size_t b = 0; b < parents.size(); b++) {
        if (facial[b] == 0) continue;
        const int parent = parents[b];
        if (parent < 0) {
            depths[b] = 1;
        } else if (depths[parent] > 0) {
            depths[b] = depths[parent] + 1;
        }
    }
    return depths;
}

inline float FacialStiffness(int depth, const FacialDynamics& dynamics) {
    const float flop = 1 + (depth > 1 ? (depth - 1) * dynamics.spread : 0);
    const float stiffness = dynamics.stiffness / flop;
    return stiffness < 1 ? 1 : stiffness;
}


}
