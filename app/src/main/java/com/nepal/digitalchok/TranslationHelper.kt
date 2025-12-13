package com.nepal.digitalchok

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

/**
 * Helper class for translating user-generated content
 * Uses Google ML Kit Translation
 * Note: ML Kit doesn't directly support Nepali, so we use Hindi (similar Devanagari script)
 * as an approximation. For production, consider Google Cloud Translation API.
 */
object TranslationHelper {
    
    private var englishToHindiTranslator: Translator? = null
    private var hindiToEnglishTranslator: Translator? = null
    
    private var isEnToHiModelReady = false
    private var isHiToEnModelReady = false
    
    /**
     * Initialize translators and download models
     * Call this early (e.g., in SplashActivity)
     */
    fun initialize(context: Context, onReady: (() -> Unit)? = null) {
        // English to Hindi (using as proxy for Nepali - both use Devanagari)
        val enToHiOptions = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.HINDI)
            .build()
        englishToHindiTranslator = Translation.getClient(enToHiOptions)
        
        // Hindi to English
        val hiToEnOptions = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.HINDI)
            .setTargetLanguage(TranslateLanguage.ENGLISH)
            .build()
        hindiToEnglishTranslator = Translation.getClient(hiToEnOptions)
        
        // Download models (WiFi preferred but not required)
        val conditions = DownloadConditions.Builder()
            .build()
        
        var modelsReady = 0
        val checkReady = {
            modelsReady++
            if (modelsReady >= 2) {
                onReady?.invoke()
            }
        }
        
        englishToHindiTranslator?.downloadModelIfNeeded(conditions)
            ?.addOnSuccessListener {
                isEnToHiModelReady = true
                checkReady()
            }
            ?.addOnFailureListener {
                checkReady()
            }
        
        hindiToEnglishTranslator?.downloadModelIfNeeded(conditions)
            ?.addOnSuccessListener {
                isHiToEnModelReady = true
                checkReady()
            }
            ?.addOnFailureListener {
                checkReady()
            }
    }
    
    /**
     * Translate text to the target language based on current app language
     */
    fun translateToCurrentLanguage(
        context: Context,
        text: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val currentLang = SettingsActivity.getSavedLanguage(context)
        
        if (currentLang == SettingsActivity.LANG_NEPALI) {
            // Translate English to Hindi/Devanagari
            translateToDevanagari(text, onSuccess, onFailure)
        } else {
            // Translate Devanagari to English
            translateToEnglish(text, onSuccess, onFailure)
        }
    }
    
    /**
     * Translate English text to Devanagari (Hindi as proxy for Nepali)
     */
    fun translateToDevanagari(
        text: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        if (text.isBlank()) {
            onSuccess(text)
            return
        }
        
        val translator = englishToHindiTranslator
        if (translator == null) {
            onFailure(Exception("Translator not initialized"))
            return
        }
        
        if (!isEnToHiModelReady) {
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    isEnToHiModelReady = true
                    performTranslation(translator, text, onSuccess, onFailure)
                }
                .addOnFailureListener { e ->
                    onFailure(e)
                }
        } else {
            performTranslation(translator, text, onSuccess, onFailure)
        }
    }
    
    /**
     * Translate Devanagari text to English
     */
    fun translateToEnglish(
        text: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        if (text.isBlank()) {
            onSuccess(text)
            return
        }
        
        val translator = hindiToEnglishTranslator
        if (translator == null) {
            onFailure(Exception("Translator not initialized"))
            return
        }
        
        if (!isHiToEnModelReady) {
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    isHiToEnModelReady = true
                    performTranslation(translator, text, onSuccess, onFailure)
                }
                .addOnFailureListener { e ->
                    onFailure(e)
                }
        } else {
            performTranslation(translator, text, onSuccess, onFailure)
        }
    }
    
    private fun performTranslation(
        translator: Translator,
        text: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        translator.translate(text)
            .addOnSuccessListener { translatedText ->
                onSuccess(translatedText)
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }
    
    /**
     * Open Google Translate for more accurate translation
     * This is a fallback for languages not supported by ML Kit
     */
    fun openGoogleTranslate(context: Context, text: String, sourceLang: String = "auto", targetLang: String = "ne") {
        try {
            val url = "https://translate.google.com/?sl=$sourceLang&tl=$targetLang&text=${Uri.encode(text)}&op=translate"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback to basic URL
            val url = "https://translate.google.com/"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }
    
    /**
     * Check if translation models are ready
     */
    fun isReady(): Boolean = isEnToHiModelReady && isHiToEnModelReady
    
    /**
     * Clean up translators
     */
    fun cleanup() {
        englishToHindiTranslator?.close()
        hindiToEnglishTranslator?.close()
        englishToHindiTranslator = null
        hindiToEnglishTranslator = null
        isEnToHiModelReady = false
        isHiToEnModelReady = false
    }
}
