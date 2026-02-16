# Add project specific ProGuard rules here.
# For more details, see http://developer.android.com/guide/developing/tools/proguard.html

# ১. যদি WebView ব্যবহার করিস তবে নিচের কমেন্ট সরিয়ে ক্লাস নেম দিতে পারিস
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# ২. ক্র্যাশ রিপোর্ট বা স্ট্যাক ট্রেস ঠিকঠাক বোঝার জন্য এই লাইনগুলো দরকার
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile


# MPAndroidChart লাইব্রেরি সেভ রাখার জন্য রুলস
# এটি না দিলে রিলিজ বিল্ডে পাই চার্ট দেখা যাবে না বা অ্যাপ ক্র্যাশ করবে।


-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**

# ৩. অ্যানিমেশন এবং অন্যান্য গ্রাফিক্স এলিমেন্ট সুরক্ষিত রাখতে
-keep class com.github.mikephil.charting.animation.Easing { *; }