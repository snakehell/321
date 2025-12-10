const OPEN_FOLDER_ICON = 'fa-folder-open';
const CLOSED_FOLDER_ICON = 'fa-folder';
const EXTENSION_ICON = 'ui-icon-triangle-1-e';

function closeFolder() {
    $(`.${EXTENSION_ICON} ~ .${OPEN_FOLDER_ICON}`).each(function () {
        $(this).removeClass(OPEN_FOLDER_ICON);
        $(this).addClass(CLOSED_FOLDER_ICON);
    });
}
