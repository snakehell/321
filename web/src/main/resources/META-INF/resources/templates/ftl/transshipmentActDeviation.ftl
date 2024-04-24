<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="utf-8"/>
    <style type="text/css">
        * {
            font-family: Calibri, sans-serif;
            font-size: 10pt;
        }
    </style>
</head>
<body>
<p>Уважаемый пользователь!</p>

<p>В РМ Движение грузов обнаружены акты с отклонениями.</p>

<br>

<#if deviationVolumeMirror??>
    <p style="font-weight: bold">"Зеркальное" отклонение</p>

    <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviation" -->
    <#list deviationVolumeMirror as act>
        <p>Акт ${act.actNumber} от ${act.actDate}</p>

    <#-- @ftlvariable name="deviationDetail" type="com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDetail" -->
        <#list act.deviationDetails as deviationDetail>
            <p>Вагоны ${deviationDetail.wagonInfo} (${deviationDetail.deviationInfo})</p>
        </#list>
    </#list>
</#if>

<br>

<#if deviationVolumePercent??>
    <p style="font-weight: bold">Отклонение более 5%</p>

    <#-- @ftlvariable name="act" type="com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviation" -->
    <#list deviationVolumePercent as act>
        <p>Акт ${act.actNumber} от ${act.actDate}</p>

    <#-- @ftlvariable name="deviationDetail" type="com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDetail" -->
        <#list act.deviationDetails as deviationDetail>
            <p>Вагон ${deviationDetail.wagonInfo} слит с отклонением ${deviationDetail.deviationInfo}%</p>
        </#list>
    </#list>
</#if>

<br>

<p>
    <i>Сообщение было отправлено автоматически. Пожалуйста, не отвечайте на данное письмо.</i><br>
    <br>
    <i>Если у Вас возникли вопросы по работе ИСУ СУПер, свяжитесь со Службой поддержки системы:</i><br>
    <i>тел.: +7(495)775-45-97</i><br>
    <i>e-mail: isu_super@lukoil.com</i>
</p>
</body>
</html>
