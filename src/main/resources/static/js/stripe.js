const paymentButton = document.querySelector('#paymentButton');

paymentButton?.addEventListener('click', () => {
    window.location.assign(paymentButton.dataset.checkoutUrl);
});
