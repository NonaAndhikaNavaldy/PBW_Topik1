document.addEventListener('DOMContentLoaded', ()=>{
    const modeGrafik = document.getElementById('mode-grafik');
    const barisGrafik = document.getElementById('.chart-row');

    if (modeGrafik) {
        modeGrafik.addEventListener('change', () =>{
            const mode = modeGrafik.value;

            barisGrafik.forEach((baris) => {
                const labelAngka = baris.querySelector('.chart-value');
                
                if (mode === 'persen') {
                    labelAngka.textContent = baris.dataset.persen;
                } else {
                    labelAngka.textContent = baris.dataset.jumlah;
                }
            });
        });
    }
});