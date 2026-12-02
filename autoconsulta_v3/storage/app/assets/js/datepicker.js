$(document).ready(function(){
    $("#datepicker").datepicker({
       format: "yyyy",
       viewMode: "years", 
       minViewMode: "years",
       autoclose:true
    });
  });

  $( function() {
    $('#seleccionAnio').change(function(){
       $('#formAnios').submit();
    });
 });