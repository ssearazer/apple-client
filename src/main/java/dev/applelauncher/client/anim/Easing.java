package dev.applelauncher.client.anim;

/**
 * Easing curves for tweened animations. Each maps normalised time
 * {@code t in [0,1]} to progress {@code [0,1]} (overshoot allowed for BACK/ELASTIC).
 */
public enum Easing {
    LINEAR {
        @Override
        public float apply(float t) {
            return t;
        }
    },
    QUAD_OUT {
        @Override
        public float apply(float t) {
            return 1 - (1 - t) * (1 - t);
        }
    },
    QUAD_IN_OUT {
        @Override
        public float apply(float t) {
            return t < 0.5f ? 2 * t * t : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
        }
    },
    CUBIC_OUT {
        @Override
        public float apply(float t) {
            return 1 - (float) Math.pow(1 - t, 3);
        }
    },
    CUBIC_IN_OUT {
        @Override
        public float apply(float t) {
            return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
        }
    },
    QUART_OUT {
        @Override
        public float apply(float t) {
            return 1 - (float) Math.pow(1 - t, 4);
        }
    },
    EXPO_OUT {
        @Override
        public float apply(float t) {
            return t >= 1 ? 1 : 1 - (float) Math.pow(2, -10 * t);
        }
    },
    BACK_OUT {
        @Override
        public float apply(float t) {
            float c1 = 1.70158f;
            float c3 = c1 + 1;
            return 1 + c3 * (float) Math.pow(t - 1, 3) + c1 * (float) Math.pow(t - 1, 2);
        }
    },
    ELASTIC_OUT {
        @Override
        public float apply(float t) {
            if (t <= 0) return 0;
            if (t >= 1) return 1;
            float c4 = (float) (2 * Math.PI) / 3;
            return (float) (Math.pow(2, -10 * t) * Math.sin((t * 10 - 0.75) * c4) + 1);
        }
    };

    public abstract float apply(float t);
}
