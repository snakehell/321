<!DOCTYPE html>
<html lang="ru">
<head>
    <#function formatDate localDateString>
        <#assign localDate = localDateString?date("yyyy-MM-dd")>
        <#return localDate?string("dd.MM.yyyy")>
    </#function>
</head>
<body>
<p>Уважаемый пользователь!</p>

<p>
    В ИСУ СУПер удалена отгрузка с НПЗ <b>${number}</b> от <b>${formatDate(date)}</b><#if vehicleNumber??>, транспортное средство <b>${vehicleNumber}</b></#if>,
    производитель <b>${producerName}</b><#if contract??>, контракт <b>${contract}</b></#if><#if ccd??>, ГТД <b>${ccd}</b></#if>, условие отгрузки <b>${shipmentCondition}</b>.<br>
    <br>

    <#if relatedDocuments?size!= 0>
        <span>Дочерние документы:
            <br>
            <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.common.shipments.TransshipmentActData" -->
            <#list relatedDocuments as act>
                ${act.type} ${act.number} от ${formatDate(act.date)} в ${act.operationPoint}<#if act.vehicleNumber??>, транспортное средство ${act.vehicleNumber}</#if>,<br>
            </#list>
            <br>
        </span>
        <br>
    </#if>
</p>
<p>
    <i>Сообщение было отправлено автоматически. Пожалуйста, не отвечайте на данное письмо.</i><br>
    <br>
    <i>Если у Вас возникли вопросы по работе ИСУ СУПер, свяжитесь со Службой поддержки системы:</i><br>
    <i>тел.: +7(495)775-45-97</i><br>
    <i>e-mail: isu_super@lukoil.com</i>
</p>
</body>
</html>
