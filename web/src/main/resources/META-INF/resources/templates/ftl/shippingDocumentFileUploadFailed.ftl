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

    <#function formatDateTime dateTimeString>
        <#assign dateTime = dateTimeString?datetime("yyyy-MM-dd'T'HH:mm:ss")>
        <#return dateTime?string("dd.MM.yyyy HH:mm:ss")>
    </#function>
</head>
<body>
<p>Уважаемый пользователь!</p>

<p>В ИСУ СУПер возникли ошибки в результате обработки файла ${fileName}, дата и время загрузки файла: ${formatDateTime(uploadDateTime)}:</p>

<#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.common.mailings.shippingdocuments.ShippingDocumentFileUploadFailedData.Message" -->
<#list messages>
    <ul>
        <#items as message>
            <li>${message.text}</li>
        </#items>
    </ul>
</#list>

<br>

<p>
    <i>Сообщение было отправлено автоматически. Пожалуйста, не отвечайте на данное письмо.</i><br>
    <br>
    <i>Если у Вас возникли вопросы по работе в ИСУ СУПер, свяжитесь со Службой поддержки системы:</i><br>
    <i>тел.: +7(495)775-45-97</i><br>
    <i>e-mail: support@lukoil.com; isu_super@lukoil.com</i>
</p>
</body>
</html>
