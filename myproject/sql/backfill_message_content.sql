UPDATE `message` m
LEFT JOIN `text_content` tc
  ON m.`content_type` = 0
 AND m.`content_id` = tc.`id`
LEFT JOIN `image_content` ic
  ON m.`content_type` = 1
 AND m.`content_id` = ic.`id`
LEFT JOIN `sys_attachment` sa
  ON m.`content_type` = 2
 AND m.`content_id` = sa.`id`
SET m.`content` = CASE
  WHEN m.`content_type` = 0 THEN tc.`content`
  WHEN m.`content_type` = 1 THEN ic.`url`
  WHEN m.`content_type` = 2 THEN sa.`name`
  ELSE m.`content`
END
WHERE (m.`content` IS NULL OR m.`content` = '')
  AND (
    (m.`content_type` = 0 AND tc.`content` IS NOT NULL)
    OR (m.`content_type` = 1 AND ic.`url` IS NOT NULL)
    OR (m.`content_type` = 2 AND sa.`name` IS NOT NULL)
  );
