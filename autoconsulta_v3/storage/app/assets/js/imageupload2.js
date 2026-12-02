function getAttachmentElement2(attachment, i) {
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
            res += `<i class="fa fa-trash" onclick="delImage2(${i})" style="z-index:9;"></i>`;
        }
        if (eslocal && habilitar) {
            res += `<i class="att-link fa fa-arrow-down" onclick="openLink2('/novedades/archivos/${attachment.name}')"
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
            res += `<i class="fa fa-trash" onclick="delImage2(${i})" style="z-index:9;"></i>`;
        }
        if (eslocal && habilitar) {
            res += `<i class="att-link fa fa-arrow-down" onclick="openLink2('/novedades/archivos/${attachment.name}')"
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

function openLink2(url) {
    window.open(url, '_blank').focus();
}

function precargarAdjuntos2(adjuntos, habilitar_carga, usuario) {
    local2 = true;
    imgcontainer.innerHTML = '';
    locales2 = archivos.length;
    files2 = [];
    habilitar2 = habilitar_carga;
    archivos2 = adjuntos;
    user_actual2 = usuario;

    var dT = new DataTransfer();

    for (var key in archivos2) {
        dT.items.add(new File([key], key));
        files2.push(new File([key], key))
    }

    input2.files = dT.files;

    showImages2();

    local2 = false;
}



let files2 = [],
    imgcontainer2 = document.getElementById('container_novedades_att'),
    browse2 = document.getElementById('att_btn_novedad'),
    input2 = document.getElementById('adjuntos_novedad'),
    locales2 = 0,
    local2 = false,
    habilitar2 = true,
    archivos2 = [],
    user_actual2 = undefined;

if (browse2) {
    browse2.addEventListener('click', () => input2.click());
}

// input change event
input2.addEventListener('change', () => {
    let file = input2.files;

    for (let i = 0; i < file.length; i++) {
        if (files2.every(e => e.name !== file[i].name)) files2.push(file[i])
    }

    input2.value = "";

    showImages2();
})


const showImages2 = () => {
    let images = '';
    var dT = new DataTransfer();

    files2 = files2.slice(0, 5);

    files2.forEach((e, i) => {
        images += getAttachmentElement2(e, i);
        dT.items.add(new File([e], e.name));
    })
    input2.files = dT.files;
    imgcontainer2.innerHTML = images;

    addbtn2 = document.getElementById('att_btn_novedad');
    addbtn2.disabled = files2.length > 4 || !habilitar2;

    if (files2.length == 0) {
        imgcontainer2.innerHTML = '<p style="margin:5px 0;font-size:.85rem">No hay archivos adjuntos</p>';
    }
}

const delImage2 = index => {
    files2.splice(index, 1);

    showImages2()
}