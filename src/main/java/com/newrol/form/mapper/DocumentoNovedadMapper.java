package com.newrol.form.mapper;

import com.newrol.form.DocumentoNovedadForm;
import com.newrol.model.Documento;
import com.newrol.model.DocumentoNovedad;

public class DocumentoNovedadMapper extends MapperImpl<DocumentoNovedad, DocumentoNovedadForm>{


	public DocumentoNovedad getEntidad(DocumentoNovedadForm form) {
		DocumentoNovedad ent = new DocumentoNovedad();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			Documento documento = new Documento();
			documento.setId(form.getIdDocumento());
			ent.setIdDocumento(documento);
			ent.setNroNovedad(form.getNroNovedad());
		}
		return ent;
	}

	public DocumentoNovedadForm getForm(DocumentoNovedad ent) {
		DocumentoNovedadForm doc = new DocumentoNovedadForm();
		if (ent != null){
			doc.setId(ent.getId());
			
			doc.setIdDocumento(ent.getIdDocumento().getId());
			doc.setNroNovedad(ent.getNroNovedad());
			doc.setNombreDocumento(ent.getIdDocumento().getNombre());
			doc.setDescripcion(ent.getIdDocumento().getDescripcion());
		}
		return doc;
	}


}