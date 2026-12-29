package example.wxjava;

import example.wxjava.CpRobotService.Outcome;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class CpRobotController {
  private final CpRobotService robot;

  public CpRobotController(CpRobotService robot) {
    this.robot = robot;
  }

  @PostMapping("/wechat/cp/groups/{groupId}/events/{eventId}/notify")
  public ResponseEntity<Void> notifyGroup(Principal operator, @PathVariable("groupId") String groupId,
      @PathVariable("eventId") String eventId) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    Outcome result = robot.send(operator.getName(), groupId, eventId);
    if (result == Outcome.UNKNOWN) {
      return ResponseEntity.status(502).build();
    }
    return result == Outcome.ACCEPTED ? ResponseEntity.accepted().build() : ResponseEntity.status(409).build();
  }
}
