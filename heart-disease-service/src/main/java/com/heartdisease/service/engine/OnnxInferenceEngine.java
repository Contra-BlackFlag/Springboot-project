package com.heartdisease.service.engine;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.Collections;
import java.util.Map;

@Component
public class OnnxInferenceEngine {

    private static final Logger log = LoggerFactory.getLogger(OnnxInferenceEngine.class);

    private final ResourceLoader resourceLoader;

    @Value("${model.onnx.path:models/general_heart_model.onnx}")
    private String modelResourcePath;

    private OrtEnvironment env;
    private OrtSession session;

    public OnnxInferenceEngine(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void init() {
        try {
            log.info("Initializing ONNX Environment and loading model from classpath: {}", modelResourcePath);
            env = OrtEnvironment.getEnvironment();
            Resource resource = resourceLoader.getResource("classpath:" + modelResourcePath);

            try (InputStream is = resource.getInputStream()) {
                byte[] modelBytes = is.readAllBytes();
                OrtSession.SessionOptions options = new OrtSession.SessionOptions();
                session = env.createSession(modelBytes, options);
                log.info("ONNX Session created successfully. Input names: {}, Output names: {}", 
                         session.getInputNames(), session.getOutputNames());
            }
        } catch (Exception e) {
            log.error("Failed to initialize ONNX Runtime inference engine", e);
            throw new RuntimeException("Could not initialize ONNX model engine", e);
        }
    }

    public synchronized PredictionResult predict(float[] features) throws OrtException {
        if (session == null || env == null) {
            throw new IllegalStateException("ONNX Inference Engine is not initialized");
        }

        // Shape: [1, 13]
        float[][] inputData = new float[][]{ features };
        try (OnnxTensor inputTensor = OnnxTensor.createTensor(env, inputData)) {
            String inputName = session.getInputNames().iterator().next();
            Map<String, OnnxTensor> inputs = Collections.singletonMap(inputName, inputTensor);

            try (OrtSession.Result results = session.run(inputs)) {
                int prediction = 0;
                float probability = 0.0f;

                // Process output tensors
                for (Map.Entry<String, ai.onnxruntime.OnnxValue> entry : results) {
                    ai.onnxruntime.OnnxValue value = entry.getValue();
                    if (value instanceof OnnxTensor tensor) {
                        long[] shape = tensor.getInfo().getShape();
                        if (tensor.getInfo().type == ai.onnxruntime.OnnxJavaType.INT64) {
                            long[] label = (long[]) tensor.getValue();
                            prediction = (int) label[0];
                        } else if (tensor.getInfo().type == ai.onnxruntime.OnnxJavaType.INT32) {
                            int[] label = (int[]) tensor.getValue();
                            prediction = label[0];
                        } else if (tensor.getInfo().type == ai.onnxruntime.OnnxJavaType.FLOAT) {
                            float[][] probs = (float[][]) tensor.getValue();
                            if (probs.length > 0 && probs[0].length >= 2) {
                                probability = probs[0][1];
                            } else if (probs.length > 0 && probs[0].length == 1) {
                                probability = probs[0][0];
                            }
                        }
                    }
                }

                // If label was predicted as 1, ensure probability reflects positive class
                if (prediction == 1 && probability == 0.0f) {
                    probability = 1.0f;
                }

                return new PredictionResult(prediction, probability);
            }
        }
    }

    @PreDestroy
    public void close() {
        try {
            if (session != null) {
                session.close();
            }
            if (env != null) {
                env.close();
            }
            log.info("ONNX Runtime resources released.");
        } catch (Exception e) {
            log.error("Error closing ONNX resources", e);
        }
    }

    public static class PredictionResult {
        private final int label;
        private final float probability;

        public PredictionResult(int label, float probability) {
            this.label = label;
            this.probability = probability;
        }

        public int getLabel() { return label; }
        public float getProbability() { return probability; }
    }
}
