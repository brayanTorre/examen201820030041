# Reglas de ProGuard/R8.
# Los modelos de Firebase se leen por reflexión; conserva sus nombres si
# habilitas minifyEnabled true en el futuro.
-keepclassmembers class com.example.directorioempleados.Empleado {
    *;
}
