document.addEventListener('DOMContentLoaded', ()=>{
    const sortSelect = document.getElementById('sort-select');

    if (sortSelect) {
        sortSelect.addEventListener('change', ()=> {
            sortSelect.closest('form').submit();
        });
    }

    const modalHapus = document.getElementById('modal-hapus');
    const teksKonfirmasi = document.getElementById('teks-konfirmasi');
    const inputUserId = document.getElementById('input-user-id');
    const btnBatal = document.getElementById('btn-batal');
    const daftarTombolHapus = document.querySelectorAll('.btn-hapus');

    daftarTombolHapus.forEach((tombol) => {
        tombol.addEventListener('click', () => {
            const id = tombol.dataset.id;
            const nama = tombol.dataset.nama;
            const jumlahGambar = tombol.dataset.jumlahGambar;

            inputTagId.value = id;
            teksKonfirmasi.textContent = `Akun ${nama} dengan ${jumlahGambar} gambar akan dihapus permanen.`;
            modalHapus.showModal();

        });

        if (btnBatal) {
            btnBatal.addEventListener('click', ()=>{
                modalHapus.close();
            });
        }
    });

});