function getAttachmentElement(attachment, i) {
    var extension = attachment.name.split('.').pop();
    var eslocal = archivos[attachment.name] != undefined;
    var res = ''
    var mismousuario = archivos[attachment.name] == user_actual;

    //console.log(attachment.name, eslocal, mismousuario, habilitar)

    if (['jpg', 'jpeg', 'png', 'svg', 'webp'].includes(extension)) {
        res += `<div class="btn btn-outline-secondary attachment img mb-2" style="cursor:default;">`;
    } else {
        res += `<div class="btn btn-outline-secondary attachment mb-2" style="cursor:default;">`;
    }

    if (eslocal && !habilitar) {
        res += `<a href="/novedades/archivos/${attachment.name}" target="_blank">`;
    }

    if (['jpg', 'jpeg', 'png', 'svg', 'webp'].includes(extension)) {
        res += `<img src="` + (eslocal ? '/novedades/archivos/' + attachment.name : URL.createObjectURL(attachment)) +
            `" alt="" class="incident-attachment"><span class="incident-attachment-text">`;

        if (!eslocal || (mismousuario && habilitar)) {
            res += `<i class="fa fa-trash" onclick="delImage(${i})" style="z-index:9;"></i>`;
        }
        if (eslocal && habilitar) {
            res += `<i class="att-link fa fa-arrow-down" onclick="openLink('/novedades/archivos/${attachment.name}')"
				style="z-index:9;"></i>`;
        }

        res += `</span>`;
    } else {
        var type = 'txt';
        if (['doc', 'docx'].includes(extension))
            type = 'doc';
        else if (['xls', 'xlsx', 'csv'].includes(extension))
            type = 'xls';
        else if (['rar', 'zip'].includes(extension))
            type = 'zip';
        else if (['ppt', 'pptx'].includes(extension))
            type = 'ppt';
        else if (extension == 'pdf')
            type = 'pdf';

        if (!eslocal || (mismousuario && habilitar)) {
            res += `<i class="fa fa-trash" onclick="delImage(${i})" style="z-index:9;"></i>`;
        }
        if (eslocal && habilitar) {
            res += `<i class="att-link fa fa-arrow-down" onclick="openLink('/novedades/archivos/${attachment.name}')"
				style="z-index:9;"></i>`;
        }

        res += `<img src="/novedades/assets/icons/${type}.png" alt="" class="p-1" height=42 width=42><br>${attachment.name}`;
    }

    if (eslocal && !habilitar) {
        res += `</a>`
    }

    res += `</div>`

    return res;

}

function openLink(url) {
    window.open(url, '_blank').focus();
}

function precargarAdjuntos(adjuntos, habilitar_carga, usuario) {
    local = true;
    imgcontainer.innerHTML = '';
    locales = archivos.length;
    files = [];
    habilitar = habilitar_carga;
    archivos = adjuntos;
    user_actual = usuario;

    var dT = new DataTransfer();

    for (var key in archivos) {
        dT.items.add(new File([key], key));
        files.push(new File([key], key))
    }

    input.files = dT.files;

    showImages();

    local = false;
}



let files = [],
    imgcontainer = document.querySelector('.image-container'),
    browse = document.querySelector('.upload-btn'),
    input = document.querySelector('.file'),
    locales = 0,
    local = false,
    habilitar = true,
    archivos = [],
    user_actual = undefined;

if (browse) {
    browse.addEventListener('click', () => input.click());
}

// input change event
input.addEventListener('change', () => {
    let file = input.files;

    for (let i = 0; i < file.length; i++) {
        if (files.every(e => e.name !== file[i].name)) files.push(file[i])
    }

    input.value = "";

    showImages();
})


const showImages = () => {
    let images = '';
    var dT = new DataTransfer();

    files = files.slice(0, 5);

    files.forEach((e, i) => {
        images += getAttachmentElement(e, i);
        dT.items.add(new File([e], e.name));
    })
    input.files = dT.files;
    imgcontainer.innerHTML = images;

    addbtn = document.getElementById('att_btn');
    addbtn.disabled = files.length > 4 || !habilitar;

    if (files.length == 0) {
        imgcontainer.innerHTML = '<p style="margin:5px 0;font-size:.85rem">No hay archivos adjuntos</p>';
    }
}

const delImage = index => {
    files.splice(index, 1);

    showImages()
}