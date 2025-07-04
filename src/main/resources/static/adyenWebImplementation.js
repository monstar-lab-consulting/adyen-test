const clientKey = document.getElementById("clientKey").innerHTML;
const { AdyenCheckout, Dropin } = window.AdyenWeb;

async function startCheckout() {
    try {
        // The candidate should implement this method
    } catch (error) {
        console.error(error);
        alert("Error occurred. Look at console for details.");
    }
}

function handleOnPaymentCompleted(response) {
    // The candidate should implement this method
}

function handleOnPaymentFailed(response) {
    // The candidate should implement this method
}

startCheckout();