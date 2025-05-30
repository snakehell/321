<!DOCTYPE html>
<html lang="ru">
<body>
<p>Уважаемый пользователь!</p>

<p>
    В ИСУ СУПер был сохранен танкер.
    <br>
    Время сохранения: <b>${updateDateTime}</b>;
    <br>
    Пользователь: <b>${userFullName}</b>;
    <br>
    Танкер: <b>${tankerName}</b>;
    <br>
    ID: <b>${id}</b>;
    <#if imo??>
    <br>
    IMO: <b>${imo}</b>;
    </#if>
    <#if mmsi??>
    <br>
    MMSI: <b>${mmsi}</b>;
    </#if>
</p>

<p>
    <i>Сообщение было отправлено автоматически. Пожалуйста, не отвечайте на данное письмо.</i><br>
    <br>
    <i>Если у Вас возникли вопросы по работе в ИСУ СУПер, свяжитесь со Службой поддержки системы:</i><br>
    <i>тел.: +7(495)775-45-97</i><br>
    <i>e-mail: support@lukoil.com; isu_super@lukoil.com</i>
</p>
</body>
</html>
