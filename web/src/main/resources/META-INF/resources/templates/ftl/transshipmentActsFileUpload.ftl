<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="utf-8"/>
    <style type="text/css">
        * {
            font-family: Calibri, sans-serif;
            font-size: 11pt;
        }
    </style>

    <#function formatDateTime dateTimeString pattern>
        <#assign dateTime = dateTimeString?datetime("yyyy-MM-dd'T'HH:mm:ss.SSSSSS")>
        <#return dateTime?string(pattern)>
    </#function>

    <#function formatDate localDateString>
        <#assign localDate = localDateString?date("yyyy-MM-dd")>
        <#return localDate?string("dd.MM.yyyy")>
    </#function>
</head>
<body>
<p>Уважаемый пользователь!</p>

<p>${formatDateTime(uploadDateTime, "dd.MM.yyyy")} в ${formatDateTime(uploadDateTime, "HH:mm:ss")} в рабочем месте «Загрузка актов перевалки» пользователем ${fullName} был загружен файл ${fileName}.</p>

<p>Результаты загрузки:</p>

<#if errors?size != 0>
    <span>Ошибки обработки:
        <br>
        <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.common.uploads.UploadResult.Message" -->
        <#list errors as error>
            ${error.message}<#sep>,
        </#list>
        <br>
    </span>
    <br>
    <br>
</#if>

<#if createdReceipts?size != 0 || createdDispatches?size != 0>
    <span style="font-weight: bold">Загружено</span>

    <#if createdReceipts?size!= 0>
        <span>Акты приема:
            <br>
            <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedAct" -->
            <#list createdReceipts as act>
                Акт ${act.number} от ${formatDate(act.date)} (${act.getMessage()})<#sep>,
            </#list>
            <br>
            Итого: ${createdReceipts?size}
        </span>
        <br>
        <br>
    </#if>

    <#if createdDispatches?size!= 0>
        <span>Акты отгрузки:
            <br>
            <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedAct" -->
            <#list createdDispatches as act>
                Акт ${act.number} от ${formatDate(act.date)} (${act.getMessage()})<#sep>,
            </#list>
            <br>
            Итого: ${createdDispatches?size}
        </span>
        <br>
        <br>
    </#if>
</#if>

<#if updatedReceipts?size != 0 || updatedDispatches?size != 0>
    <span style="font-weight: bold">Обновлено</span>
    <br>

    <#if updatedReceipts?size!= 0>
        <span>Акты приема:
            <br>
            <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedAct" -->
            <#list updatedReceipts as act>
                Акт ${act.number} от ${formatDate(act.date)} (${act.getMessage()})<#sep>,
            </#list>
            <br>
            Итого: ${updatedReceipts?size}
        </span>
        <br>
        <br>
    </#if>

    <#if updatedDispatches?size!= 0>
        <span>Акты отгрузки:
            <br>
            <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedAct" -->
            <#list updatedDispatches as act>
                Акт ${act.number} от ${formatDate(act.date)} (${act.getMessage()})<#sep>,
            </#list>
            <br>
            Итого: ${updatedDispatches?size}
        </span>
        <br>
        <br>
    </#if>
</#if>

<#if errorReceipts?size != 0 || errorDispatches?size != 0>
    <span style="font-weight: bold">Ошибки</span>
    <br>

    <#if errorReceipts?size!= 0>
        <span>Акты приема:
            <br>
            <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedAct" -->
            <#list errorReceipts as act>
                Акт ${act.number} от ${formatDate(act.date)} (${act.getMessage()})<#sep>,<br>
            </#list>
            <br>
            Итого: ${errorReceipts?size}
        </span>
        <br>
        <br>
    </#if>

    <#if errorDispatches?size!= 0>
        <span>Акты отгрузки:
            <br>
            <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedAct" -->
            <#list errorDispatches as act>
                Акт ${act.number} от ${formatDate(act.date)} (${act.getMessage()})<#sep>,<br>
            </#list>
            <br>
            Итого: ${errorDispatches?size}
        </span>
        <br>
        <br>
    </#if>
</#if>

<p>
    <i>Сообщение было отправлено автоматически. Пожалуйста, не отвечайте на данное письмо.</i><br>
    <br>
    <i>Если у Вас возникли вопросы по работе ИСУ СУПер, свяжитесь со Службой поддержки системы:</i><br>
    <i>тел.: +7(495)775-45-97</i><br>
    <i>e-mail: isu_super@lukoil.com</i>
</p>
</body>
</html>
