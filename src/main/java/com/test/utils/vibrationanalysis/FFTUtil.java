package com.test.utils.vibrationanalysis;

/**
 * FFTUtil - Fast Fourier Transform implementation for vibration frequency analysis
 * Provides FFT computation and frequency analysis capabilities
 */
public class FFTUtil {
    
    /**
     * Compute FFT using Cooley-Tukey algorithm
     * Input signal should have length that is power of 2
     */
    public static Complex[] fft(double[] signal) {
        int n = signal.length;
        
        // Base case
        if (n <= 1) {
            return new Complex[]{new Complex(signal[0], 0)};
        }
        
        // Ensure power of 2
        if ((n & (n - 1)) != 0) {
            double[] padded = new double[nextPowerOf2(n)];
            System.arraycopy(signal, 0, padded, 0, n);
            return fft(padded);
        }
        
        // Divide
        double[] even = new double[n / 2];
        double[] odd = new double[n / 2];
        
        for (int i = 0; i < n / 2; i++) {
            even[i] = signal[2 * i];
            odd[i] = signal[2 * i + 1];
        }
        
        // Conquer
        Complex[] fftEven = fft(even);
        Complex[] fftOdd = fft(odd);
        
        // Combine
        Complex[] result = new Complex[n];
        for (int k = 0; k < n / 2; k++) {
            double angle = -2.0 * Math.PI * k / n;
            Complex wn = new Complex(Math.cos(angle), Math.sin(angle));
            Complex t = wn.multiply(fftOdd[k]);
            
            result[k] = fftEven[k].add(t);
            result[k + n / 2] = fftEven[k].subtract(t);
        }
        
        return result;
    }
    
    /**
     * Apply Hann window to reduce spectral leakage
     */
    public static double[] applyHannWindow(double[] signal) {
        int n = signal.length;
        double[] windowed = new double[n];
        
        for (int i = 0; i < n; i++) {
            double window = 0.5 * (1.0 - Math.cos(2.0 * Math.PI * i / (n - 1)));
            windowed[i] = signal[i] * window;
        }
        
        return windowed;
    }
    
    /**
     * Calculate magnitude spectrum from FFT result
     */
    public static double[] getMagnitudeSpectrum(Complex[] fft) {
        int n = fft.length;
        double[] magnitude = new double[n / 2]; // Only positive frequencies
        
        for (int i = 0; i < n / 2; i++) {
            magnitude[i] = fft[i].abs() / (n / 2);
        }
        
        return magnitude;
    }
    
    /**
     * Calculate frequency values corresponding to FFT bins
     */
    public static double[] getFrequencies(int fftSize, double samplingRate) {
        double[] frequencies = new double[fftSize / 2];
        double frequencyResolution = samplingRate / fftSize;
        
        for (int i = 0; i < fftSize / 2; i++) {
            frequencies[i] = i * frequencyResolution;
        }
        
        return frequencies;
    }
    
    /**
     * Find nearest power of 2
     */
    private static int nextPowerOf2(int n) {
        int power = 1;
        while (power < n) {
            power *= 2;
        }
        return power;
    }
    
    /**
     * Complex number class for FFT computation
     */
    public static class Complex {
        private double real;
        private double imag;
        
        public Complex(double real, double imag) {
            this.real = real;
            this.imag = imag;
        }
        
        public Complex add(Complex other) {
            return new Complex(this.real + other.real, this.imag + other.imag);
        }
        
        public Complex subtract(Complex other) {
            return new Complex(this.real - other.real, this.imag - other.imag);
        }
        
        public Complex multiply(Complex other) {
            double newReal = this.real * other.real - this.imag * other.imag;
            double newImag = this.real * other.imag + this.imag * other.real;
            return new Complex(newReal, newImag);
        }
        
        public double abs() {
            return Math.sqrt(real * real + imag * imag);
        }
    }
}

