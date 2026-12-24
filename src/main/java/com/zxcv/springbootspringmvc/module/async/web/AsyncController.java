package com.zxcv.springbootspringmvc.module.async.web;

import com.zxcv.springbootspringmvc.common.logging.ExceptionLogUtils;
import com.zxcv.springbootspringmvc.module.async.service.AsyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/async")
@RequiredArgsConstructor
public class AsyncController {

    private final AsyncService asyncService;

    @PostMapping("/send-email-async")
    public String sendEmailAsync(@RequestParam String to) {
        asyncService.sendEmailAsync(to);
        log.info("Response is ready");
        return "Done";
    }

    @GetMapping("/get-data-parallel")
    public List<String> getDataParallel() {
        // start all calls first, they run at the same time
        var profile = asyncService.getData("profile");
        var orders = asyncService.getData("orders");
        var points = asyncService.getData("points");

        // then wait for the results
        return List.of(profile.join(), orders.join(), points.join());
    }

    // common mistake : join() right after each call, so they run one by one
    @GetMapping("/get-data-parallel-wrong")
    public List<String> getDataParallelWrong() {
        var profile = asyncService.getData("profile").join();
        var orders = asyncService.getData("orders").join();
        var points = asyncService.getData("points").join();
        return List.of(profile, orders, points);
    }

    @GetMapping("/get-data-parallel-safe")
    public List<String> getDataParallelSafe(@RequestParam String mode) {// mode : normal, error, slow
        var profile = asyncService.getData("profile");
        var orders = asyncService.getOrders(mode)
                .orTimeout(3, TimeUnit.SECONDS)// stop waiting after 3 sec
                .exceptionally(ex -> {// runs on error or timeout
                    log.warn("Failed to get orders, using default value. Exception summary : {}", ExceptionLogUtils.summarize(ex));
                    return "orders unavailable";
                });

        return List.of(profile.join(), orders.join());
    }

}
