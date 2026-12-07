(() => {
    const input = document.getElementById("fromCheckinDateToCheckoutDate");
    if (!input) {
        return;
    }

    const {checkinDate, checkoutDate} = input.form.elements;
    const dateFormat = "Y-m-d";
    const isoDate = /^\d{4}-\d{2}-\d{2}$/;
    const defaultDate = [];
    if (isoDate.test(checkinDate.value)) {
        defaultDate.push(checkinDate.value);
        if (isoDate.test(checkoutDate.value) && checkoutDate.value > checkinDate.value) {
            defaultDate.push(checkoutDate.value);
        }
    }

    const maxDate = new Date();
    maxDate.setMonth(maxDate.getMonth() + 3);

    function syncDates(selectedDates, displayValue, picker) {
        const [start, end] = selectedDates;
        checkinDate.value = start ? picker.formatDate(start, dateFormat) : "";
        checkoutDate.value = end ? picker.formatDate(end, dateFormat) : "";
    }

    window.flatpickr(input, {
        mode: "range",
        locale: "ja",
        dateFormat,
        minDate: "today",
        maxDate,
        defaultDate,
        onReady: syncDates,
        onChange: syncDates
    });
})();
