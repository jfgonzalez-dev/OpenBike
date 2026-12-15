package dev.jfgonzalez.openbike.controller;

import dev.jfgonzalez.openbike.service.AuditLogService;
import dev.jfgonzalez.openbike.service.CorredorService;
import dev.jfgonzalez.openbike.service.EquipoService;
import dev.jfgonzalez.openbike.service.EtapaService;
import dev.jfgonzalez.openbike.service.SeguimientoService;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.jfgonzalez.openbike.model.AccionEnum;
import dev.jfgonzalez.openbike.model.Usuario;
import dev.jfgonzalez.openbike.model.UsuarioRolEnum;
import dev.jfgonzalez.openbike.service.CompeticionService;
import dev.jfgonzalez.openbike.service.UsuarioService;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;



@Controller
@RequestMapping("/admin")
public class ControlPanelController {

    private static final String SESSION_USER_ID = "activeUserId";

    private final AuditLogService auditLogService;
    private final SeguimientoService seguimientoService;
    private final CorredorService corredorService;
    private final EquipoService equipoService;
    private final EtapaService etapaService;
    private final UsuarioService usuarioService;
    private final CompeticionService competicionService;

    public ControlPanelController (
        UsuarioService usuarioService,
        CompeticionService competicionService,
        EtapaService etapaService,
        EquipoService equipoService,
        CorredorService corredorService,
        SeguimientoService seguimientoService,
        AuditLogService auditLogService
    ) {
        this.usuarioService = usuarioService;
        this.competicionService = competicionService;
        this.etapaService = etapaService;
        this.equipoService = equipoService;
        this.corredorService = corredorService;
        this.seguimientoService = seguimientoService;
        this.auditLogService = auditLogService;
    }
    
    @GetMapping
    public String controlPanel(Model model) {
        List<Usuario> usuarios = usuarioService.getAll();

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("totalUsuariosActivos", usuarioService.getUsuariosActivosCount());
        model.addAttribute("totalCompeticiones", competicionService.count());
        model.addAttribute("totalEtapas", etapaService.count());
        model.addAttribute("totalEquipos", equipoService.count());
        model.addAttribute("totalCorredores", corredorService.count());
        model.addAttribute("totalSeguimientos", seguimientoService.count());
        model.addAttribute("logs", auditLogService.getLogs());

        return "panel/admin";
    }

    @PostMapping("/usuarios/{id}/toggle-activo")
    public String toggleActivo(
        @PathVariable Long id,
        @RequestParam(name = "actorId", required = false) Long actorId,
        HttpSession session,
        RedirectAttributes redirectAttributes
    ) {
        Usuario target = usuarioService.findById(id);

        if (target != null) {
            boolean nextState = !target.isActivo();
            target.setActivo(nextState);
            usuarioService.save(target);

            Usuario actor = resolveActor(actorId, session, target);
            AccionEnum accion = nextState ? AccionEnum.ACTIVATE_USER : AccionEnum.DEACTIVATE_USER;
            String detalles = "Cuenta con ID #" + target.getId() + " perteneciente a " + target.getNombre() + " " + (nextState ? "" : "des") + "activada.";
            auditLogService.log(actor, accion, detalles);
            redirectAttributes.addFlashAttribute("mensaje", nextState ? "Usuario activado." : "Usuario desactivado.");

        }
                
        return "redirect:/admin";
    }
    
    private Usuario resolveActor(Long actorId, HttpSession session, Usuario fallback) {
        if (actorId != null) {
            Usuario found = usuarioService.findById(actorId);
            if (found != null) {
                return found;
            }
        }
        Object sessionId = session.getAttribute(SESSION_USER_ID);
        if (sessionId instanceof Long id) {
            Usuario found = usuarioService.findById(id);
            if (found != null) {
                return found;
            }
        }
        return fallback;
    }

    @PostMapping("/usuarios/{id}/toggle-rol")
    public String toggleRol(
        @PathVariable Long id,
        @RequestParam(name = "actorId", required = false) Long actorId,
        HttpSession session,
        RedirectAttributes redirectAttributes
    ) {
        Usuario target = usuarioService.findById(id);

        if (target != null) {
            UsuarioRolEnum currentRole = target.getRol() != null ? target.getRol() : UsuarioRolEnum.USER;
            boolean promoting = currentRole != UsuarioRolEnum.ADMIN;
            UsuarioRolEnum nextRole = promoting ? UsuarioRolEnum.ADMIN : UsuarioRolEnum.USER;

            target.setRol(nextRole);
            usuarioService.save(target);

            Usuario actor = resolveActor(actorId, session, target);
            AccionEnum accion = promoting ? AccionEnum.PROMOTE_USER : AccionEnum.DEMOTE_USER;
            String detalles = "Cuenta con ID #" + target.getId() + " perteneciente a " + target.getNombre()
                    + (promoting ? " promovida a ADMIN." : " rebajada a USER.");

            auditLogService.log(actor, accion, detalles);
            redirectAttributes.addFlashAttribute(
                "mensaje",
                promoting ? "Usuario promovido a ADMIN." : "Usuario cambiado a USER."
            );
        }

        return "redirect:/admin";
    }
}
