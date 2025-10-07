/**
 * Keyboard navigation for table input fields
 * @param {string[]} columnClasses - Array of CSS classes that identify editable columns
 *
 * Usage in your JSF page:
 *
 * <h:outputScript name="keyboardTableNavigation.js" />
 * <script>
 *     initKeyboardNavigation([
 *         'startOfThePeriodRemainsAmount',
 *         'mobileLeftoversAmount',
 *         'acceptanceOglAmount',
 *         'deliveryAmount'
 *     ]);
 * </script>
 */
function initKeyboardNavigation(columnClasses) {
    if (!columnClasses || columnClasses.length === 0) {
        console.warn('keyboardNavigation: No column classes provided');
        return;
    }

    // Store column classes globally
    window._keyboardNavColumnClasses = columnClasses;

    // Initial setup
    setupKeyboardNavigation();
}

function onNavigationCellFocus(input) {
    if (!input.hasKeyboardNavigation) {
        setupKeyboardNavigation();
    }
}

function setupKeyboardNavigation() {
    const columnClasses = window._keyboardNavColumnClasses;

    if (!columnClasses || columnClasses.length === 0) {
        console.warn('keyboardNavigation: No column classes defined in global state');
        return;
    }

    // Find all td cells with column classes
    const selector =  columnClasses.map(cls => 'td.' + cls).join(', ');
    const cells = document.querySelectorAll(selector);

    cells.forEach(cell => {
        const input = findEditableInput(cell);
        if (!input || input.hasKeyboardNavigation) return;

        input.addEventListener('keydown', function(e) {
            let targetInput = null;

            switch(e.key) {
                case 'ArrowUp':
                    e.preventDefault();
                    targetInput = findInputByClass(this, 'up');
                    break;
                case 'ArrowDown':
                    e.preventDefault();
                    targetInput = findInputByClass(this, 'down');
                    break;
                case 'ArrowLeft':
                    if (this.selectionStart === 0) {
                        e.preventDefault();
                        targetInput = findInputByClass(this, 'left');
                    }
                    break;
                case 'ArrowRight':
                    if (this.selectionStart === this.value.length) {
                        e.preventDefault();
                        targetInput = findInputByClass(this, 'right');
                    }
                    break;
            }

            if (targetInput) {
                targetInput.focus();
                targetInput.select();
            }
        });

        input.hasKeyboardNavigation = true;
    });

    function findInputByClass(currentInput, direction) {
        const currentCell = currentInput.closest('td');
        if (!currentCell) return null;

        let currentColumnClass = null;

        for (let className of  window._keyboardNavColumnClasses) {
            if (currentCell.classList.contains(className)) {
                currentColumnClass = className;
                break;
            }
        }

        if (direction === 'up' || direction === 'down') {
            if (!currentColumnClass) return null;

            // Get all cells with the same column class
            const allCellsInColumn = document.querySelectorAll('td.' + currentColumnClass);
            const cellsArray = Array.from(allCellsInColumn);

            const currentIndex = cellsArray.indexOf(currentCell);
            if (currentIndex === -1) return null;

            // Search in the appropriate direction until we find a valid input
            const step = direction === 'up' ? -1 : 1;
            for (let targetIndex = currentIndex + step;
                 targetIndex >= 0 && targetIndex < cellsArray.length;
                 targetIndex += step) {

                const targetCell = cellsArray[targetIndex];
                const input = findEditableInput(targetCell);
                if (input) {
                    return input;
                }
            }

            return null;
        }

        if (direction === 'left' || direction === 'right') {
            const currentRow = currentInput.closest('tr');
            const cells = Array.from(currentRow.children);
            const currentIndex = cells.indexOf(currentCell);
            const step = direction === 'left' ? -1 : 1;

            for (let i = currentIndex + step; i >= 0 && i < cells.length; i += step) {
                const cell = cells[i];
                const input = findEditableInput(cell);
                if (input) {
                    return input;
                }
            }
        }

        return null;
    }

    function findEditableInput(cell) {
        const input = cell.querySelector('input[type="text"]');

        if (!input || input.disabled || input.readOnly) {
            return null;
        }

        return input;
    }
}