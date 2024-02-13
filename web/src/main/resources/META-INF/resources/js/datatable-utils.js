function toggleRowsSelection(event) {
    $('.ui-datatable-data tr [id*="rowSelectedCheckbox:checkbox"]').each(function () {
        if ($(event.target).is(':checked')) {
            $(this).prop('checked', true)
        } else {
            $(this).prop('checked', false)
        }
    })
}
