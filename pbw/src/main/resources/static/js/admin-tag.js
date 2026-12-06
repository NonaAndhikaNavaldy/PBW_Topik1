document.addEventListener('DOMContentLoaded', () =>{
    const formTambahTag = document.getElementById('form-tambah-tag');
    const inputTagBaru = document.getElementById('input-tag-baru');
    const errorTag= document.getElementById('error-tag');

    if (formTambahTag) {
        formTambahTag.addEventListener('submit', (event) => {
            const nilaiTag = inputTagBaru.value.trim();

            if (nilaiTag === '') {
                event.preventDefault();
                errorTag.textContent = 'Nama tag tidak boleh kosong';
                inputTagBaru.focus;
                return;
            }

            inputTagBaru.value = nilaiTag.toLowerCase();
            errorTag.textContent = '';
        });
    }


    const sortSelect = document.getElementById('sort-select');

    if (sortSelect) {
        sortSelect.addEventListener('change', ()=> {
            sortSelect.closest('form').submit();
        });
    }


    const modalHapus = document.getElementById('modal-hapus');
    const teksKonfirmasi = document.getElementById('teks-konfirmasi');
    const inputTagId = document.getElementById('input-tag-id');
    const btnBatal = document.getElementById('btn-batal');
    const daftarTombolHapus = document.querySelectorAll('.btn-hapus');

    daftarTombolHapus.forEach((tombol) => {
        tombol.addEventListener('click', () => {
            const id = tombol.dataset.id;
            const nama = tombol.dataset.nama;
            const jumlahGambar = tombol.dataset.jumlahGambar;

            inputTagId.value = id;
            teksKonfirmasi.textContent = `Tag ${nama} akan dihapus dari ${jumlahGambar} gambar. Gambar tidak ikut dihapus.`;
            modalHapus.showModal();

        });
    });

    if (btnBatal) {
        btnBatal.addEventListener('click', () => {
            modalHapus.close();
        });
    }

});