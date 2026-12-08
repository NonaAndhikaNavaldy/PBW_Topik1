function togglePassword(inputId, btn) {
    const input = document.getElementById(inputId);
    const img = btn.querySelector('img');

    if(!input || !img) return;
    
    if(input.type === 'password') {
        input.type = 'text';
        img.src = 'assets/eye-open.png';
    } else {
        input.type = 'password';
        img.src = 'assets/eye-close.png';
    }
}