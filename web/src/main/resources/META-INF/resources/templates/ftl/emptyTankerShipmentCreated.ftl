<!DOCTYPE html>
<html lang="ru">
<body>
<p>Уважаемый пользователь!</p>

<p>В ИСУ СУПер для первичной отгрузки с условием отгрузки Водный транспорт не найден танкер.</p>

<p>
    ID: <b>${id}</b><br>
    Номер документа: <b>${number}</b><br>
    Дата документа: <b>${date}</b><br>
    Производитель: <b>${producerName}</b><br>
    Продукт: <b>${productName}</b><br>
    Пункт назначения: <b>${destinationPointName}</b><br>
    <#if contract??>Контракт: <b>${contract}</b></#if><br>
    <#if ccd??>ГТД: <b>${ccd}</b></#if><br>
</p>

<p>Название танкера: <#if vehicleNumber??><b>${vehicleNumber}</b></#if><br></p>

<p>
    <i>Сообщение было отправлено автоматически. Пожалуйста, не отвечайте на данное письмо.</i><br>
    <br>
    <i>Если у Вас возникли вопросы по работе в ИСУ СУПер, свяжитесь со Службой поддержки системы:</i><br>
    <i>тел.: +7(495)775-45-97</i><br>
    <i>e-mail: support@lukoil.com; isu_super@lukoil.com</i>
</p>
</body>
</html>
