package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.CondicionIVA;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.TipoEmpresa;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;

@Service
public class EmpresaServices {
    private EmpresaRepository empresaRepository;

    public EmpresaServices(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    // Métodos públicos
    public void guardarEmpresa(Empresa empresa) {
        Empresa empresaLimpia = validarEmpresa(empresa);
        empresaRepository.save(empresaLimpia);
    }

    public void editarEmpresa(Long id, String nombre) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con el ID: " + id));
        empresa.setRazonSocial(validarString(nombre, "Razón Social"));
        empresaRepository.save(empresa);
    }

    public void eliminarEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con el ID: " + id));
        empresaRepository.delete(empresa);
    }

    public List<Empresa> listarEmpresa() {
        return empresaRepository.findAll();
    }

    // Métodos personalizados
    public List<Empresa> listarRazonSocial(String razonSocial) {
        String razonSocialLimpia = validarString(razonSocial, "Razón Social");
        return empresaRepository.findByRazonSocial(razonSocialLimpia);
    }

    public List<Empresa> listarCuit(String cuit) {
        String cuitLimpio = validarCuit(cuit);
        return empresaRepository.findByCuit(cuitLimpio);
    }

    public List<Empresa> listarCondicionIva(CondicionIVA condicionIva) {
        if (condicionIva == null) {
            throw new RuntimeException("Ingrese condición IVA");
        }
        return empresaRepository.findByCondicionIva(condicionIva);
    }

    public List<Empresa> listarTipoEmpresa(TipoEmpresa tipoEmpresa) {
        if (tipoEmpresa == null) {
            throw new RuntimeException("Ingrese tipo de empresa");
        }
        return empresaRepository.findByTipoEmpresa(tipoEmpresa);
    }

    public List<Empresa> listarEstadoAprobacion(EstadoAprobacion estadoAprobacion) {
        if (estadoAprobacion == null) {
            throw new RuntimeException("Ingrese estado de aprobación");
        }
        return empresaRepository.findByEstadoAprobacion(estadoAprobacion);
    }

    // Métodos privados
    private Empresa validarEmpresa(Empresa empresa) {
        if (empresa == null) {
            throw new RuntimeException("Empresa inexistente");
        }

        Empresa empresaLimpia = new Empresa();

        if (empresa.getUsuario() == null) {
            throw new RuntimeException("Ingrese usuario");
        }
        empresaLimpia.setUsuario(empresa.getUsuario());
        empresaLimpia.setRazonSocial(validarString(empresa.getRazonSocial(), "Razón Social"));
        empresaLimpia.setCuit(validarCuit(empresa.getCuit()));

        if (empresa.getCondicionIva() == null) {
            throw new RuntimeException("Ingrese condición IVA");
        }
        empresaLimpia.setCondicionIva(empresa.getCondicionIva());
        empresaLimpia.setDireccionFiscal(validarString(empresa.getDireccionFiscal(), "Dirección fiscal"));
        empresaLimpia.setDireccionComercial(validarString(empresa.getDireccionComercial(), "Dirección comercial"));
        empresaLimpia.setRepresentanteLegal(validarString(empresa.getRepresentanteLegal(), "Representante legal"));

        if (empresa.getTipoEmpresa() == null) {
            throw new RuntimeException("Ingrese tipo de empresa");
        }
        empresaLimpia.setTipoEmpresa(empresa.getTipoEmpresa());

        if (empresa.getEstadoAprobacion() == null) {
            empresaLimpia.setEstadoAprobacion(EstadoAprobacion.PENDIENTE);
        } else {
            empresaLimpia.setEstadoAprobacion(empresa.getEstadoAprobacion());
        }

        empresaLimpia.setAdminAprobador(empresa.getAdminAprobador());
        return empresaLimpia;
    }

    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }

    private String validarCuit(String cuit) {
        if (cuit == null || cuit.strip().isEmpty()) {
            throw new RuntimeException("CUIT erróneo");
        }
        String cuitLimpio = cuit.strip().replace("-", "");
        if (cuitLimpio.length() != 11) {
            throw new RuntimeException("CUIT erróneo");
        }
        return cuitLimpio;
    }
}
