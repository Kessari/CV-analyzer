package com.example.cvanalyzer.utils;

/**
 * Result - نموذج عام للنتائج
 * 
 * يستخدم لإرجاع النتائج من العمليات غير المتزامنة
 * 
 * @param <T> نوع البيانات المُرجعة
 */
public class Result<T> {

    public enum Status {
        SUCCESS,
        ERROR,
        LOADING
    }

    private final Status status;
    private final T data;
    private final String errorMessage;
    private final String message;

    private Result(Status status, T data, String errorMessage, String message) {
        this.status = status;
        this.data = data;
        this.errorMessage = errorMessage;
        this.message = message;
    }

    /**
     * إنشاء نتيجة ناجحة
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(Status.SUCCESS, data, null, null);
    }

    /**
     * Create a successful result with an informational message for the UI.
     */
    public static <T> Result<T> success(T data, String message) {
        return new Result<>(Status.SUCCESS, data, null, message);
    }

    /**
     * إنشاء نتيجة فاشلة
     */
    public static <T> Result<T> error(String errorMessage) {
        return new Result<>(Status.ERROR, null, errorMessage, null);
    }

    /**
     * إنشاء حالة تحميل
     */
    public static <T> Result<T> loading() {
        return new Result<>(Status.LOADING, null, null, null);
    }

    /**
     * التحقق من نجاح العملية
     */
    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    /**
     * التحقق من التحميل
     */
    public boolean isLoading() {
        return status == Status.LOADING;
    }

    public Status getStatus() {
        return status;
    }

    /**
     * الحصول على البيانات
     */
    public T getData() {
        return data;
    }

    /**
     * الحصول على رسالة الخطأ
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Optional informational message (e.g., cached/offline notice).
     */
    public String getMessage() {
        return message;
    }

    /**
     * الحصول على cvId (للـ CV Result)
     */
    public int getCvId() {
        if (data instanceof Integer) {
            return (Integer) data;
        }
        // Helper specifically for AnalysisResult if wrapped
        if (data != null) {
            try {
                // Try reflection or casting if T is known, but avoiding direct coupling here is
                // better.
                // For simple Integer cases:
                return -1;
            } catch (Exception e) {
                return -1;
            }
        }
        return -1;
    }
}
