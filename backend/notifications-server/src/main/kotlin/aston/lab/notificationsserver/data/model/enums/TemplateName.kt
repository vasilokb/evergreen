package aston.lab.notificationsserver.data.model.enums

import aston.lab.notificationsserver.exception.TemplateNotFoundException

enum class TemplateName() {

    LOAN_REQUEST_STATUS_CHANGED,
    CURRENT_ACCOUNT_STATUS_CHANGED;

    companion object {
       @JvmStatic
       fun fromValue(value: String): TemplateName {
           try{
               return TemplateName.valueOf(value)
           } catch (e: IllegalArgumentException) {
               throw TemplateNotFoundException("Шаблон сообщения не найден - $value")
           }
       }
    }

}