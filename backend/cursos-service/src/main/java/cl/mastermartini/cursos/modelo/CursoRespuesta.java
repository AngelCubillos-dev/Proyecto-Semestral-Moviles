package cl.mastermartini.cursos.modelo;

public record CursoRespuesta(
        Long id, String titulo, String categoria, String descripcion, String imagen, String nivel,
        int minutos, int cupos, String modalidades, String leccionIds, long inscritos, long cuposDisponibles
) {
    public static CursoRespuesta de(Curso c, long inscritos) {
        return new CursoRespuesta(c.getId(), c.getTitulo(), c.getCategoria(), c.getDescripcion(), c.getImagen(),
                c.getNivel(), c.getMinutos(), c.getCupos(), c.getModalidades(),
                c.getLeccionIds() == null ? "" : c.getLeccionIds(), inscritos, Math.max(0, c.getCupos() - inscritos));
    }
}
